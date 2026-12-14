package pt.utp.estg.pp.printhub.dto;

/**
 * Unidades de um material, calculadas nas consultas das estatísticas e usadas internamente pelo
 * {@code StatsService}.
 *
 * @param materialId   identificador do material
 * @param materialName nome do material
 * @param units        total de unidades
 */
public record MaterialUnits(
        Integer materialId,
        String materialName,
        Long units
) {
}
