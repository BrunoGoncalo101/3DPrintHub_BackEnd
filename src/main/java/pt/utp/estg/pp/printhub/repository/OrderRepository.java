package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.utp.estg.pp.printhub.dto.MonthlySalesResponse;
import pt.utp.estg.pp.printhub.dto.OrderStatusCountResponse;
import pt.utp.estg.pp.printhub.entity.Order;
import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA das encomendas ({@link Order}), incluindo pesquisas para o administrador e estatísticas de vendas.
 */
public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * Procura uma encomenda pelo identificador, mas só se pertencer ao cliente indicado.
     *
     * @param id     identificador da encomenda
     * @param userId identificador do cliente
     * @return a encomenda, se existir e pertencer ao cliente
     */
    Optional<Order> findByIdAndUserId(Integer id, Integer userId);

    /**
     * Lista as encomendas de um cliente, da mais recente para a mais antiga.
     *
     * @param userId identificador do cliente
     * @return lista de encomendas (pode vir vazia)
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Integer userId);

    /**
     * Pesquisa de encomendas para o administrador. Cada filtro só é aplicado se vier preenchido.
     *
     * @param status estado pretendido, ou {@code null} para todos
     * @param from   data/hora inicial (inclusive), ou {@code null}
     * @param to     data/hora final (exclusive), ou {@code null}
     * @return encomendas encontradas, da mais recente para a mais antiga
     */
    @Query("""
            SELECT o FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
              AND (:from IS NULL OR o.createdAt >= :from)
              AND (:to IS NULL OR o.createdAt < :to)
            ORDER BY o.createdAt DESC
            """)
    List<Order> search(@Param("status") OrderStatus status,
                       @Param("from") LocalDateTime from,
                       @Param("to") LocalDateTime to);

    /**
     * Calcula o número de encomendas e o total faturado por mês, considerando apenas os estados indicados.
     *
     * @param statuses estados a incluir (por exemplo, encomendas pagas ou concluídas)
     * @return uma linha por ano/mês, por ordem cronológica
     */
    @Query("""
            SELECT new pt.utp.estg.pp.printhub.dto.MonthlySalesResponse(
                extract(year from o.createdAt),
                extract(month from o.createdAt),
                count(o),
                sum(o.total))
            FROM Order o
            WHERE o.status IN :statuses
            GROUP BY extract(year from o.createdAt), extract(month from o.createdAt)
            ORDER BY extract(year from o.createdAt), extract(month from o.createdAt)
            """)
    List<MonthlySalesResponse> salesByMonth(@Param("statuses") Collection<OrderStatus> statuses);

    /**
     * Conta as encomendas existentes em cada estado.
     *
     * @return uma linha por estado, com o respetivo número de encomendas
     */
    @Query("""
            SELECT new pt.utp.estg.pp.printhub.dto.OrderStatusCountResponse(o.status, count(o))
            FROM Order o
            GROUP BY o.status
            """)
    List<OrderStatusCountResponse> countByStatus();
}
