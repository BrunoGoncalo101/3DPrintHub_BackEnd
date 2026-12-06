package pt.utp.estg.pp.printhub.dto;

public record MaterialUsageResponse(
        Integer materialId,
        String materialName,
        long orderUnits,
        long customRequestUnits,
        long totalUnits
) {
}
