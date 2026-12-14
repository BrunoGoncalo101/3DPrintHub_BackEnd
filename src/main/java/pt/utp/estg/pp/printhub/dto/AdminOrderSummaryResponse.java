package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Resumo de uma encomenda na listagem do administrador.
 *
 * @param id            identificador da encomenda
 * @param customerName  nome do cliente, ou "&lt;nome&gt; (convidado)" nas encomendas sem conta
 * @param customerEmail email do cliente ou do convidado (pode ser {@code null})
 * @param status        estado atual
 * @param total         valor total
 * @param createdAt     data e hora de criação
 * @param itemCount     número de linhas da encomenda
 */
public record AdminOrderSummaryResponse(
        Integer id,
        String customerName,
        String customerEmail,
        OrderStatus status,
        BigDecimal total,
        LocalDateTime createdAt,
        int itemCount
) {
}