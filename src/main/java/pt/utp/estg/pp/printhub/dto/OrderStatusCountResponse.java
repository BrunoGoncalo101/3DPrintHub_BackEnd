package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

/**
 * Número de encomendas num determinado estado.
 *
 * @param status estado da encomenda
 * @param count  número de encomendas nesse estado
 */
public record OrderStatusCountResponse(
        OrderStatus status,
        Long count
) {
}
