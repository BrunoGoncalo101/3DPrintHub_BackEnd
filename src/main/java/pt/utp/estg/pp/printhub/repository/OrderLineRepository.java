package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.utp.estg.pp.printhub.dto.MaterialUnits;
import pt.utp.estg.pp.printhub.entity.OrderLine;
import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.util.Collection;
import java.util.List;

/**
 * Repositório JPA de {@link pt.utp.estg.pp.printhub.entity.OrderLine}.
 */
public interface OrderLineRepository extends JpaRepository<OrderLine, Integer> {

    /**
     * Soma as unidades vendidas de cada material nas encomendas que estejam num dos estados indicados.
     *
     * @param statuses estados de encomenda a considerar
     * @return unidades por material
     */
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
