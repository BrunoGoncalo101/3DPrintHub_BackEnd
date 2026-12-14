package pt.utp.estg.pp.printhub.dto;

import java.util.List;

/**
 * Detalhe de uma encomenda do cliente: dados da encomenda e histórico de estados.
 *
 * @param order   dados da encomenda, com as linhas
 * @param history mudanças de estado, da mais antiga para a mais recente
 */
public record OrderDetailResponse(
        OrderResponse order,
        List<OrderStatusHistoryResponse> history
) {
}