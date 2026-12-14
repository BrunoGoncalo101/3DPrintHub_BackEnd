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

/**
 * Controlador REST das estatísticas de administração, sob o caminho {@code /admin/stats}.
 * <p>Reservado a administradores ({@code ROLE_ADMIN}). Devolve dados agregados de vendas, estados das
 * encomendas e utilização de materiais.</p>
 */
@RestController
@RequestMapping("/admin/stats")
@Tag(name = "Admin - Estatísticas", description = "Estatísticas de vendas, encomendas e materiais (só administradores)")
public class AdminStatsController {

    private final StatsService statsService;

    public AdminStatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /**
     * Devolve o total vendido e o número de encomendas por mês.
     * <p>Contam as encomendas pagas, em impressão, concluídas e enviadas, e o valor inclui os portes.
     * A lista vem ordenada do mês mais antigo para o mais recente.</p>
     *
     * @return lista de vendas mensais (pode vir vazia)
     */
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

    /**
     * Devolve o número de encomendas em cada estado.
     * <p>Todos os estados aparecem sempre, mesmo que não tenham encomendas.</p>
     *
     * @return lista com um elemento por estado de encomenda
     */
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

    /**
     * Devolve os materiais mais utilizados.
     * <p>As unidades somam as linhas das encomendas pagas, em impressão, concluídas e enviadas
     * com os pedidos personalizados aprovados.</p>
     *
     * @param limit número máximo de materiais a devolver, entre 1 e 50 (parâmetro {@code limite}, por defeito 5)
     * @return lista de materiais por ordem decrescente de utilização (pode vir vazia)
     */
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
