package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.CreateOrderRequest;
import pt.utp.estg.pp.printhub.dto.CustomerOrderSummaryResponse;
import pt.utp.estg.pp.printhub.dto.OrderDetailResponse;
import pt.utp.estg.pp.printhub.dto.OrderResponse;
import pt.utp.estg.pp.printhub.service.OrderService;

import java.util.List;

/**
 * Controlador REST das encomendas do cliente com sessão iniciada ({@code /orders}).
 * <p>
 * O cliente é identificado pelo token JWT e só tem acesso às suas próprias encomendas.
 */
@RestController
@RequestMapping("/orders")
@Tag(name = "Encomendas", description = "Encomendas do cliente com sessão iniciada")
public class OrderController {

    private final OrderService orderService;

    /**
     * Construtor com injeção de dependências.
     *
     * @param orderService serviço com a lógica das encomendas
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Cria uma encomenda a partir do carrinho ({@code POST /orders}). Responde 201.
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param request morada de entrega
     * @return encomenda criada, no estado {@code PENDING_PAYMENT}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar encomenda",
            description = "Cria uma encomenda com os itens do carrinho, reserva o filamento necessário (stock em gramas), "
                    + "calcula portes (4,99 € abaixo de 50 €, grátis a partir daí) e total, e esvazia o carrinho. "
                    + "A encomenda fica no estado PENDING_PAYMENT.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Encomenda criada"),
            @ApiResponse(responseCode = "400", description = "Carrinho vazio, produto indisponível ou morada inválida"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente para um dos produtos (nada é guardado)")
    })
    public OrderResponse create(@AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody CreateOrderRequest request) {
        return orderService.createFromCart(currentUserId(jwt), request);
    }

    /**
     * Simula o pagamento de uma encomenda ({@code POST /orders/{id}/payment}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param id identificador da encomenda
     * @return encomenda paga
     */
    @PostMapping("/{id}/payment")
    @Operation(summary = "Pagar encomenda (simulado)",
            description = "Marca a encomenda como paga (PENDING_PAYMENT → PAID). Não há cobrança real.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encomenda paga"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "404", description = "Encomenda não existe ou não pertence ao cliente"),
            @ApiResponse(responseCode = "409", description = "A encomenda já não está por pagar")
    })
    public OrderResponse pay(@AuthenticationPrincipal Jwt jwt,
                             @Parameter(description = "Id da encomenda", example = "1")
                             @PathVariable Integer id) {
        return orderService.pay(currentUserId(jwt), id);
    }

    /**
     * Lista as encomendas do cliente ({@code GET /orders}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @return resumo das encomendas, da mais recente para a mais antiga
     */
    @GetMapping
    @Operation(summary = "As minhas encomendas",
            description = "Lista as encomendas do cliente, da mais recente para a mais antiga.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de encomendas (pode vir vazia)"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada")
    })
    public List<CustomerOrderSummaryResponse> listMine(@AuthenticationPrincipal Jwt jwt) {
        return orderService.listMine(currentUserId(jwt));
    }

    /**
     * Devolve o detalhe de uma encomenda do cliente ({@code GET /orders/{id}}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param id identificador da encomenda
     * @return linhas, portes, total e histórico de estados
     */
    @GetMapping("/{id}")
    @Operation(summary = "Detalhe da encomenda",
            description = "Linhas, subtotal, portes, total, morada, estado e histórico de estados de uma encomenda do cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalhe da encomenda"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "404", description = "Encomenda não existe ou não pertence ao cliente")
    })
    public OrderDetailResponse getMine(@AuthenticationPrincipal Jwt jwt,
                                       @Parameter(description = "Id da encomenda", example = "1")
                                       @PathVariable Integer id) {
        return orderService.getMine(currentUserId(jwt), id);
    }

    /**
     * Lê o identificador do utilizador a partir do token.
     *
     * @param jwt token do utilizador
     * @return identificador do utilizador
     * @throws ResponseStatusException 401 se não houver token
     */
    private Integer currentUserId(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É preciso iniciar sessão.");
        }
        return Integer.valueOf(jwt.getSubject());
    }
}