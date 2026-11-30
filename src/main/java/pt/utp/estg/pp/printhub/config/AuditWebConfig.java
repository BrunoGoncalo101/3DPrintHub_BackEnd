package pt.utp.estg.pp.printhub.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pt.utp.estg.pp.printhub.service.AuditService;

/** Liga o registo automático de auditoria às rotas de administração. */
@Configuration
public class AuditWebConfig implements WebMvcConfigurer {

    private final ObjectProvider<AuditService> auditServiceProvider;

    public AuditWebConfig(ObjectProvider<AuditService> auditServiceProvider) {
        this.auditServiceProvider = auditServiceProvider;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminAuditInterceptor(auditServiceProvider))
                .addPathPatterns("/admin/**")
                // Estes já têm registo detalhado no próprio service, ou são só de leitura
                .excludePathPatterns("/admin/utilizadores/**", "/admin/audit-logs/**");
    }
}