package pt.utp.estg.pp.printhub.dto;

/**
 * Utilização de um material, devolvida pelas estatísticas de administração.
 *
 * @param materialId         identificador do material
 * @param materialName       nome do material
 * @param orderUnits         unidades usadas em encomendas contadas como venda
 * @param customRequestUnits unidades usadas em pedidos personalizados aprovados
 * @param totalUnits         soma das unidades de encomendas e de pedidos personalizados
 */
public record MaterialUsageResponse(
        Integer materialId,
        String materialName,
        long orderUnits,
        long customRequestUnits,
        long totalUnits
) {
}
