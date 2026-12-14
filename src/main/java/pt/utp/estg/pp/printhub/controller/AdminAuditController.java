package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.AuditLogResponse;
import pt.utp.estg.pp.printhub.service.AuditService;

import java.util.List;

/**
 * Consulta dos registos de auditoria pelo administrador.
 * <p>
 * Protegido por {@code /admin/**} no {@link pt.utp.estg.pp.printhub.config.SecurityConfig}.
 */
@RestController
@RequestMapping("/admin/audit-logs")
@Tag(name = "Admin - Auditoria", description = "Consulta de registos de auditoria e ações críticas (só administradores)")
public class AdminAuditController {

    private final AuditService auditService;

    /**
     * Cria o controller.
     *
     * @param auditService serviço de auditoria
     */
    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * Devolve os registos mais recentes primeiro, com filtro opcional por entidade
     * (por exemplo, {@code ?entidade=utilizadores} ou {@code ?entidade=products}).
     *
     * @param entity entidade a filtrar; sem valor, devolve todas
     * @param limit  número máximo de registos (entre 1 e 200; por defeito 50)
     * @return registos de auditoria
     */
    @GetMapping
    @Operation(summary = "Consultar registos de auditoria", description = "Devolve o histórico de ações administrativas e alterações críticas registadas no sistema.")
    public List<AuditLogResponse> list(@RequestParam(name = "entidade", required = false) String entity,
                                       @RequestParam(name = "limite", defaultValue = "50") int limit) {
        return auditService.list(entity, limit);
    }
}