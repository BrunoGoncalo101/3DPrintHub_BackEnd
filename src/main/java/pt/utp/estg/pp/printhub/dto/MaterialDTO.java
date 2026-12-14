package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Dados de um material de impressão, incluindo as cores disponíveis.
 *
 * @param id               identificador do material
 * @param name             nome do material
 * @param pricePerGram     preço por grama
 * @param density          densidade do material
 * @param active           indica se o material está ativo
 * @param description      descrição do material
 * @param printTemperature temperatura de impressão
 * @param strength         resistência do material
 * @param recommendedFor   utilizações recomendadas
 * @param colors           cores disponíveis para este material
 */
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
    /**
     * Cria um material só com os dados essenciais, sem descrição, características nem cores.
     *
     * @param id           identificador do material
     * @param name         nome do material
     * @param pricePerGram preço por grama
     * @param density      densidade
     * @param active       indica se o material está ativo
     */
    public MaterialDTO(
            Integer id,
            String name,
            BigDecimal pricePerGram,
            BigDecimal density,
            Boolean active) {
        this(id, name, pricePerGram, density, active, null, null, null, null, List.of());
    }
}