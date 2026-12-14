package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Resumo de uma encomenda na lista "as minhas encomendas" do cliente.
 *
 * @param id        identificador da encomenda
 * @param status    estado atual
 * @param total     valor total
 * @param createdAt data e hora de criação
 * @param itemCount número de linhas da encomenda
 */
public record CustomerOrderSummaryResponse(
        Integer id,
        OrderStatus status,
        BigDecimal total,
        LocalDateTime createdAt,
        int itemCount
) {
}