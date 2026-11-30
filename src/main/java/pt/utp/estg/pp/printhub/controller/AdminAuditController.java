package pt.utp.estg.pp.printhub.controller;

import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.AuditLogResponse;
import pt.utp.estg.pp.printhub.service.AuditService;

import java.util.List;

/** Consulta da auditoria pelo administrador. Protegido por /admin/** no SecurityConfig. */
@RestController
@RequestMapping("/admin/audit-logs")
public class AdminAuditController {

    private final AuditService auditService;

    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /** Registos mais recentes primeiro; filtro opcional por entidade (ex.: ?entidade=utilizadores). */
    @GetMapping
    public List<AuditLogResponse> list(@RequestParam(name = "entidade", required = false) String entity,
                                       @RequestParam(name = "limite", defaultValue = "50") int limit) {
        return auditService.list(entity, limit);
    }
}