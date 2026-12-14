package pt.utp.estg.pp.printhub.dto;

import java.math.BigDecimal;

/**
 * Vendas de um mês, devolvidas pelas estatísticas de administração.
 *
 * @param year       ano
 * @param month      mês, de 1 a 12
 * @param orderCount número de encomendas contadas como venda nesse mês
 * @param totalSales total vendido nesse mês, incluindo os portes
 */
public record MonthlySalesResponse(
        Integer year,
        Integer month,
        Long orderCount,
        BigDecimal totalSales
) {
}
