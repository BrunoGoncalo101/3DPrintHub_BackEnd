package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.utp.estg.pp.printhub.dto.MaterialUsageResponse;
import pt.utp.estg.pp.printhub.dto.MonthlySalesResponse;
import pt.utp.estg.pp.printhub.dto.OrderStatusCountResponse;
import pt.utp.estg.pp.printhub.service.StatsService;

import java.util.List;

@RestController
@RequestMapping("/admin/stats")
@Tag(name = "Admin - Estatísticas", description = "Estatísticas de vendas, encomendas e materiais (só administradores)")
public class AdminStatsController {

    private final StatsService statsService;

    public AdminStatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/sales-by-month")
    @Operation(summary = "Vendas por mês",
            description = "Total vendido e número de encomendas por mês, do mais antigo para o mais recente. "
                    + "Contam as encomendas pagas, em impressão, concluídas e enviadas; "
                    + "ficam de fora as por pagar e as canceladas. O valor inclui os portes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vendas por mês (pode vir vazia)"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "403", description = "O utilizador não é administrador")
    })
    public List<MonthlySalesResponse> salesByMonth() {
        return statsService.salesByMonth();
    }

    @GetMapping("/orders-by-status")
    @Operation(summary = "Encomendas por estado",
            description = "Número de encomendas em cada estado. Os seis estados aparecem sempre, mesmo com zero encomendas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Número de encomendas por estado"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "403", description = "O utilizador não é administrador")
    })
    public List<OrderStatusCountResponse> ordersByStatus() {
        return statsService.ordersByStatus();
    }

    @GetMapping("/top-materials")
    @Operation(summary = "Materiais mais utilizados",
            description = "Materiais ordenados pelas unidades usadas em encomendas (pagas, em impressão, concluídas e enviadas) "
                    + "e em pedidos personalizados aprovados. O limite por defeito é 5 e o máximo é 50.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Materiais mais utilizados (pode vir vazia)"),
            @ApiResponse(responseCode = "400", description = "Limite fora do intervalo permitido"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "403", description = "O utilizador não é administrador")
    })
    public List<MaterialUsageResponse> topMaterials(@RequestParam(name = "limite", defaultValue = "5") int limit) {
        return statsService.topMaterials(limit);
    }
}
