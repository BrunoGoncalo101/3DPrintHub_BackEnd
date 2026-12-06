package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

public record OrderStatusCountResponse(
        OrderStatus status,
        Long count
) {
}
