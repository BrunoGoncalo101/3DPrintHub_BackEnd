package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

public record MonthlySalesResponse(
        Integer year,
        Integer month,
        Long orderCount,
        BigDecimal totalSales
) {
}
