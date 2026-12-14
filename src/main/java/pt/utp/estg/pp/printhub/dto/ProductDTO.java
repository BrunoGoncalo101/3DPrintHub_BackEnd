package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

/**
 * Dados de um produto do catálogo, usados nos pedidos e nas respostas da API.
 *
 * @param id           identificador do produto
 * @param name         nome do produto
 * @param description  descrição (máximo 500 caracteres)
 * @param basePrice    preço base, em euros
 * @param imageUrl     endereço da imagem do produto
 * @param dimensions   dimensões do produto
 * @param active       indica se o produto está ativo no catálogo
 * @param categoryId   identificador da categoria
 * @param material     nome do material do produto (por defeito {@code PLA})
 * @param rating       avaliação média
 * @param ratingCount  número de avaliações
 * @param layerHeight  altura de camada de impressão, em milímetros
 * @param oldPrice     preço anterior, quando o produto está em promoção
 */
public record ProductDTO(
        Integer id,
        String name,
        String description,
        BigDecimal basePrice,
        String imageUrl,
        String dimensions,
        Boolean active,
        Integer categoryId,
        String material,
        BigDecimal rating,
        Integer ratingCount,
        BigDecimal layerHeight,
        BigDecimal oldPrice
) {
    /**
     * Cria um produto com os valores por defeito de material ({@code PLA}), avaliação ({@code 4.80}),
     * número de avaliações ({@code 12}), altura de camada ({@code 0.20}) e sem preço antigo.
     *
     * @param id          identificador do produto
     * @param name        nome do produto
     * @param description descrição
     * @param basePrice   preço base
     * @param imageUrl    endereço da imagem
     * @param dimensions  dimensões
     * @param active      indica se o produto está ativo
     * @param categoryId  identificador da categoria
     */
    public ProductDTO(
            Integer id,
            String name,
            String description,
            BigDecimal basePrice,
            String imageUrl,
            String dimensions,
            Boolean active,
            Integer categoryId) {
        this(id, name, description, basePrice, imageUrl, dimensions, active, categoryId,
                "PLA", new BigDecimal("4.80"), 12, new BigDecimal("0.20"), null);
    }
}