package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.entity.AuditLog;

import java.time.LocalDateTime;

/**
 * Registo de auditoria devolvido ao administrador.
 *
 * @param id        identificador do registo
 * @param userId    identificador de quem fez a ação
 * @param userEmail email de quem fez a ação
 * @param action    ação realizada
 * @param entity    entidade afetada
 * @param entityId  identificador da entidade afetada
 * @param details   descrição da alteração
 * @param createdAt data e hora do registo
 */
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
    /**
     * Converte a entidade em DTO.
     *
     * @param log registo de auditoria
     * @return dados do registo
     */
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getUserId(), log.getUserEmail(), log.getAction(),
                log.getEntity(), log.getEntityId(), log.getDetails(), log.getCreatedAt());
    }
}