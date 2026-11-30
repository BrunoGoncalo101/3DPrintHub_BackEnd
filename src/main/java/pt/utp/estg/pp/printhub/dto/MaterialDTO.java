package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;
import java.util.List;

public record MaterialDTO(
        Integer id,
        String name,
        BigDecimal pricePerGram,
        BigDecimal density,
        Boolean active,
        String description,
        String printTemperature,
        String strength,
        String recommendedFor,
        List<ColorOptionDTO> colors
) {
    public MaterialDTO(
            Integer id,
            String name,
            BigDecimal pricePerGram,
            BigDecimal density,
            Boolean active) {
        this(id, name, pricePerGram, density, active, null, null, null, null, List.of());
    }
}