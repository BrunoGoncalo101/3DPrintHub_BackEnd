
package pt.utp.estg.pp.printhub.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import pt.utp.estg.pp.printhub.dto.MaterialUnits;
import pt.utp.estg.pp.printhub.entity.CustomRequest;
import pt.utp.estg.pp.printhub.model.CustomRequestStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CustomRequestRepository
        extends JpaRepository<CustomRequest, Integer> {

    // Obter pedidos por estado, ordenados pela data de criação
    List<CustomRequest> findByStatusOrderByCreatedAtAsc(
            CustomRequestStatus status
    );

    // Obter pedidos por vários estados (ex.: fila de produção PAID e IN_PRODUCTION)
    List<CustomRequest> findByStatusInOrderByCreatedAtAsc(
            List<CustomRequestStatus> statuses
    );

    List<CustomRequest> findByUserIdOrderByCreatedAtDesc(Integer userId);

    // Bloquear um pedido durante a aprovação ou rejeição
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM CustomRequest p WHERE p.id = :requestId")
    Optional<CustomRequest> findByIdForUpdate(
            @Param("requestId") Integer requestId
    );

    @Query("""
            SELECT p FROM CustomRequest p
            WHERE p.status IN :terminalStatuses
              AND COALESCE(p.finishedAt, p.createdAt) < :cutoffDate
            """)
    List<CustomRequest> findFinishedBefore(
            @Param("terminalStatuses") List<CustomRequestStatus> terminalStatuses,
            @Param("cutoffDate") LocalDateTime cutoffDate
    );

    boolean existsByFileIdAndStatus(Integer fileId, CustomRequestStatus status);

    @Query("""
            SELECT new pt.utp.estg.pp.printhub.dto.MaterialUnits(m.id, m.name, SUM(r.quantity))
            FROM CustomRequest r, Material m
            WHERE m.id = r.materialId
              AND r.status = :status
            GROUP BY m.id, m.name
            """)
    List<MaterialUnits> unitsByMaterial(@Param("status") CustomRequestStatus status);
}
