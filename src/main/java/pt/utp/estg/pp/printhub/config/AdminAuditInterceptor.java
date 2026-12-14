package pt.utp.estg.pp.printhub.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import pt.utp.estg.pp.printhub.service.AuditService;

import java.util.Map;
import java.util.Set;

/**
 * Regista na auditoria os pedidos de escrita (POST, PUT, PATCH e DELETE) concluídos com sucesso
 * em {@code /admin/**}, como alterar o catálogo ou mudar o estado de uma encomenda.
 * <p>
 * Desta forma, as ações de administração dos vários módulos ficam registadas sem ser necessário
 * alterar o código de cada um.
 */
public class AdminAuditInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AdminAuditInterceptor.class);
    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final ObjectProvider<AuditService> auditServiceProvider;

    /**
     * Cria o interceptor.
     *
     * @param auditServiceProvider fornece o serviço de auditoria (pode não existir nos testes)
     */
    public AdminAuditInterceptor(ObjectProvider<AuditService> auditServiceProvider) {
        this.auditServiceProvider = auditServiceProvider;
    }

    /**
     * Depois de o pedido terminar, grava um registo com a ação (método e rota), a entidade e o seu identificador.
     * <p>
     * Os pedidos de leitura, os pedidos com erro (código 400 ou superior) e os que lançaram exceção são ignorados.
     * Uma falha ao gravar a auditoria é apenas escrita no log e nunca faz falhar uma operação já concluída.
     *
     * @param request  pedido HTTP
     * @param response resposta HTTP
     * @param handler  controller que tratou o pedido
     * @param ex       exceção lançada pelo controller, ou {@code null}
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        if (!WRITE_METHODS.contains(request.getMethod()) || ex != null || response.getStatus() >= 400) {
            return;
        }
        AuditService auditService = auditServiceProvider.getIfAvailable();
        if (auditService == null) {
            return;
        }

        Object patternAttr = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String pattern = patternAttr != null ? patternAttr.toString() : request.getRequestURI();
        String action = request.getMethod() + " " + pattern;

        try {
            auditService.record(action, entityFrom(pattern), entityIdFrom(request),
                    "Concluído com o código " + response.getStatus() + ".");
        } catch (RuntimeException e) {
            // A auditoria nunca deve fazer falhar uma operação que já foi concluída
            log.warn("Falha ao registar a auditoria de {}", action, e);
        }
    }

    /**
     * Obtém o nome da entidade a partir da rota, por exemplo {@code /admin/orders/{id}/state} dá {@code orders}.
     *
     * @param pattern padrão da rota que tratou o pedido
     * @return nome da entidade
     */
    private static String entityFrom(String pattern) {
        String[] parts = pattern.split("/");
        return parts.length > 2 ? parts[2] : "admin";
    }

    /**
     * Obtém o identificador da entidade a partir das variáveis da rota (de preferência {@code id}).
     *
     * @param request pedido HTTP
     * @return identificador da entidade, ou {@code null} se a rota não tiver variáveis
     */
    @SuppressWarnings("unchecked")
    private static String entityIdFrom(HttpServletRequest request) {
        Object attr = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (!(attr instanceof Map<?, ?> vars) || vars.isEmpty()) {
            return null;
        }
        Map<String, String> uriVars = (Map<String, String>) vars;
        return uriVars.getOrDefault("id", uriVars.values().iterator().next());
    }
}