package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

/**
 * Linha de uma encomenda devolvida pela API.
 *
 * @param productId    identificador do produto
 * @param productName  nome do produto
 * @param materialName nome do material
 * @param colorName    nome da cor
 * @param quantity     quantidade encomendada
 * @param unitPrice    preço unitário no momento da compra
 * @param subtotal     preço unitário × quantidade
 */
public record OrderLineResponse(
        Integer productId,
        String productName,
        String materialName,
        String colorName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}