package pt.utp.estg.pp.printhub.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pt.utp.estg.pp.printhub.service.AuditService;

/**
 * Liga o registo automático de auditoria ({@link AdminAuditInterceptor}) às rotas de administração.
 */
@Configuration
public class AuditWebConfig implements WebMvcConfigurer {

    private final ObjectProvider<AuditService> auditServiceProvider;

    /**
     * Cria a configuração.
     *
     * @param auditServiceProvider fornece o serviço de auditoria ao interceptor quando é necessário
     */
    public AuditWebConfig(ObjectProvider<AuditService> auditServiceProvider) {
        this.auditServiceProvider = auditServiceProvider;
    }

    /**
     * Regista o interceptor em {@code /admin/**}.
     * <p>
     * Ficam de fora {@code /admin/users/**}, cujas ações já têm um registo detalhado no
     * {@code AdminUserService}, e {@code /admin/audit-logs/**}, que é só de leitura.
     *
     * @param registry registo de interceptores do Spring MVC
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminAuditInterceptor(auditServiceProvider))
                .addPathPatterns("/admin/**")
                // Estes já têm registo detalhado no próprio service, ou são só de leitura
                .excludePathPatterns("/admin/users/**", "/admin/audit-logs/**");
    }
}