package pt.utp.estg.pp.printhub.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.utp.estg.pp.printhub.dto.AuditLogResponse;
import pt.utp.estg.pp.printhub.entity.AuditLog;
import pt.utp.estg.pp.printhub.repository.AuditLogRepository;

import java.util.List;

/** Registo e consulta da auditoria. Quem fez a ação é lido do token do pedido atual. */
@Service
public class AuditService {

    private static final int MAX_DETAILS = 500;
    private static final int MAX_LIMIT = 200;

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(String action, String entity, Object entityId, String details) {
        Actor actor = currentActor();
        auditLogRepository.save(new AuditLog(actor.id(), actor.email(), action, entity,
                entityId == null ? null : entityId.toString(), truncate(details)));
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> list(String entity, int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_LIMIT);
        PageRequest page = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<AuditLog> logs = (entity == null || entity.isBlank())
                ? auditLogRepository.findAllBy(page)
                : auditLogRepository.findByEntity(entity.trim(), page);
        return logs.stream().map(AuditLogResponse::from).toList();
    }

    private record Actor(Integer id, String email) {
    }

    private static Actor currentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            Jwt jwt = token.getToken();
            try {
                return new Actor(Integer.valueOf(jwt.getSubject()), jwt.getClaimAsString("email"));
            } catch (NumberFormatException e) {
                return new Actor(null, jwt.getClaimAsString("email"));
            }
        }
        return new Actor(null, null);
    }

    private static String truncate(String details) {
        return (details == null || details.length() <= MAX_DETAILS) ? details : details.substring(0, MAX_DETAILS);
    }
}