package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

/**
 * Item do carrinho devolvido pela API.
 *
 * @param id              identificador do item no carrinho
 * @param productId       identificador do produto
 * @param productName     nome do produto
 * @param productImageUrl caminho da imagem do produto
 * @param materialName    nome do material escolhido
 * @param colorName       nome da cor escolhida
 * @param quantity        quantidade
 * @param unitPrice       preço unitário atual do produto
 * @param subtotal        preço unitário × quantidade
 */
public record CartItemResponse(
        Integer id,
        Integer productId,
        String productName,
        String productImageUrl,
        String materialName,
        String colorName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}