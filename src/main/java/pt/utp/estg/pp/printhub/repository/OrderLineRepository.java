package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.utp.estg.pp.printhub.dto.MaterialUnits;
import pt.utp.estg.pp.printhub.entity.OrderLine;
import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.util.Collection;
import java.util.List;

public interface OrderLineRepository extends JpaRepository<OrderLine, Integer> {

    @Query("""
            SELECT new pt.utp.estg.pp.printhub.dto.MaterialUnits(m.id, m.name, SUM(l.quantity))
            FROM OrderLine l
            JOIN l.material m
            JOIN l.order o
            WHERE o.status IN :statuses
            GROUP BY m.id, m.name
            """)
    List<MaterialUnits> unitsByMaterial(@Param("statuses") Collection<OrderStatus> statuses);
}
