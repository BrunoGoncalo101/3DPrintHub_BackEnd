package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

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