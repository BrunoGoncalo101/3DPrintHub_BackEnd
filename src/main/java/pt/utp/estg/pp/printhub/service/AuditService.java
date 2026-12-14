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

/**
 * Registo e consulta da auditoria das ações de administração e das ações críticas.
 * <p>
 * Quem fez a ação é lido do token do pedido atual, pelo que os outros módulos só têm de indicar o que aconteceu.
 */
@Service
public class AuditService {

    private static final int MAX_DETAILS = 500;
    private static final int MAX_LIMIT = 200;

    private final AuditLogRepository auditLogRepository;

    /**
     * Cria o serviço.
     *
     * @param auditLogRepository repositório dos registos de auditoria
     */
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Grava um registo de auditoria. Os detalhes são cortados a 500 caracteres.
     *
     * @param action   ação realizada (por exemplo, {@code BLOQUEAR_UTILIZADOR} ou {@code PATCH /admin/orders/{id}/state})
     * @param entity   entidade afetada (por exemplo, {@code utilizadores} ou {@code orders})
     * @param entityId identificador da entidade, ou {@code null}
     * @param details  descrição da alteração, ou {@code null}
     */
    @Transactional
    public void record(String action, String entity, Object entityId, String details) {
        Actor actor = currentActor();
        auditLogRepository.save(new AuditLog(actor.id(), actor.email(), action, entity,
                entityId == null ? null : entityId.toString(), truncate(details)));
    }

    /**
     * Devolve os registos mais recentes primeiro.
     *
     * @param entity entidade a filtrar; {@code null} ou vazio devolve todas
     * @param limit  número máximo de registos (ajustado para o intervalo de 1 a 200)
     * @return registos de auditoria
     */
    @Transactional(readOnly = true)
    public List<AuditLogResponse> list(String entity, int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_LIMIT);
        PageRequest page = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<AuditLog> logs = (entity == null || entity.isBlank())
                ? auditLogRepository.findAllBy(page)
                : auditLogRepository.findByEntity(entity.trim(), page);
        return logs.stream().map(AuditLogResponse::from).toList();
    }

    /**
     * Utilizador que realizou a ação.
     *
     * @param id    identificador do utilizador, ou {@code null}
     * @param email email do utilizador, ou {@code null}
     */
    private record Actor(Integer id, String email) {
    }

    /**
     * Obtém o utilizador do pedido atual a partir do token JWT.
     *
     * @return o utilizador, ou um {@link Actor} vazio se o pedido não tiver token
     */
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

    /**
     * Corta os detalhes ao tamanho máximo da coluna.
     *
     * @param details detalhes da ação
     * @return os detalhes, com 500 caracteres no máximo
     */
    private static String truncate(String details) {
        return (details == null || details.length() <= MAX_DETAILS) ? details : details.substring(0, MAX_DETAILS);
    }
}