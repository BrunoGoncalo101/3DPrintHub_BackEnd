package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.time.LocalDateTime;

/**
 * Registo do histórico de estados de uma encomenda devolvido pela API.
 *
 * @param previousStatus estado anterior ({@code null} no registo de criação)
 * @param newStatus      novo estado
 * @param changedBy      nome de quem fez a mudança ({@code null} se foi um convidado)
 * @param changedAt      data e hora da mudança
 */
public record OrderStatusHistoryResponse(
        OrderStatus previousStatus,
        OrderStatus newStatus,
        String changedBy,
        LocalDateTime changedAt
) {
}