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
 * Regista na auditoria os pedidos de escrita bem-sucedidos em /admin/**
 * (por exemplo, aprovar um pedido, mudar o estado de uma encomenda ou alterar o catálogo).
 */
public class AdminAuditInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AdminAuditInterceptor.class);
    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final ObjectProvider<AuditService> auditServiceProvider;

    public AdminAuditInterceptor(ObjectProvider<AuditService> auditServiceProvider) {
        this.auditServiceProvider = auditServiceProvider;
    }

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

    /** "/admin/encomendas/{id}/estado" → "encomendas" */
    private static String entityFrom(String pattern) {
        String[] parts = pattern.split("/");
        return parts.length > 2 ? parts[2] : "admin";
    }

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