package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Carrinho de compras devolvido pela API.
 *
 * @param items itens do carrinho
 * @param total soma dos subtotais de todos os itens
 */
public record CartResponse(
        List<CartItemResponse> items,
        BigDecimal total
) {
}