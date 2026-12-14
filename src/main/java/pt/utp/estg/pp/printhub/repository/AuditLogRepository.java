package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.AuditLog;

import java.util.List;

/**
 * Acesso à tabela {@code auditoria}.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Devolve uma página de registos de todas as entidades.
     *
     * @param pageable tamanho da página e ordenação
     * @return registos
     */
    List<AuditLog> findAllBy(Pageable pageable);

    /**
     * Devolve uma página de registos de uma entidade.
     *
     * @param entity   entidade a filtrar
     * @param pageable tamanho da página e ordenação
     * @return registos
     */
    List<AuditLog> findByEntity(String entity, Pageable pageable);
}