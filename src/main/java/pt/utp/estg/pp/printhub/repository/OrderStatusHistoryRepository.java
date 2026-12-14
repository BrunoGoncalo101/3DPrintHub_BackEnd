package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.OrderStatusHistory;

import java.util.List;

/** Repositório JPA do histórico de estados das encomendas ({@link OrderStatusHistory}). */
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Integer> {

    /**
     * Devolve as mudanças de estado de uma encomenda, da mais antiga para a mais recente.
     *
     * @param orderId identificador da encomenda
     * @return registos do histórico
     */
    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Integer orderId);
}