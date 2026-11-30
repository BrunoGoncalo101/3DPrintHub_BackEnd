package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.entity.AuditLog;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Integer userId,
        String userEmail,
        String action,
        String entity,
        String entityId,
        String details,
        LocalDateTime createdAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getUserId(), log.getUserEmail(), log.getAction(),
                log.getEntity(), log.getEntityId(), log.getDetails(), log.getCreatedAt());
    }
}