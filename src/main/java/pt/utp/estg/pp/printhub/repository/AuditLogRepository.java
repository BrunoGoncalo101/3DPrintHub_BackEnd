package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.AuditLog;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findAllBy(Pageable pageable);

    List<AuditLog> findByEntity(String entity, Pageable pageable);
}