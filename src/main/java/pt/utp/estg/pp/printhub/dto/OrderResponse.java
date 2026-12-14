package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Encomenda devolvida pela API, com as suas linhas.
 *
 * @param id              identificador da encomenda
 * @param status          estado atual
 * @param subtotal        soma dos produtos, sem portes
 * @param shippingCost    portes de envio
 * @param total           valor total (subtotal + portes)
 * @param shippingAddress morada de entrega
 * @param createdAt       data e hora de criação
 * @param lines           linhas da encomenda
 */
public record OrderResponse(
        Integer id,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal shippingCost,
        BigDecimal total,
        String shippingAddress,
        LocalDateTime createdAt,
        List<OrderLineResponse> lines
) {
}