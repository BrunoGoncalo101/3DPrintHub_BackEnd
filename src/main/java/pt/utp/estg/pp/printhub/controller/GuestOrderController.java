package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.GuestOrderRequest;
import pt.utp.estg.pp.printhub.dto.GuestPaymentRequest;
import pt.utp.estg.pp.printhub.dto.OrderResponse;
import pt.utp.estg.pp.printhub.service.OrderService;

/**
 * Controlador REST da compra sem conta ({@code /orders/guest}).
 * <p>
 * Os endpoints são públicos (não precisam de token). Para pagar, o convidado
 * tem de indicar o mesmo contacto usado ao criar a encomenda.
 */
@RestController
@RequestMapping("/orders/guest")
@Tag(name = "Encomendas - Convidado", description = "Compra sem conta (RF-025)")
@SecurityRequirements
public class GuestOrderController {

    private final OrderService orderService;

    /**
     * Construtor com injeção de dependências.
     *
     * @param orderService serviço com a lógica das encomendas
     */
    public GuestOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Cria uma encomenda como convidado ({@code POST /orders/guest}). Responde 201.
     *
     * @param request nome, morada, contacto e produtos
     * @return encomenda criada, no estado {@code PENDING_PAYMENT}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar encomenda como convidado",
            description = "Sem sessão iniciada. São obrigatórios o nome, a morada e um contacto (email ou telemóvel). "
                    + "Os produtos vêm no pedido (o carrinho do convidado fica no front-end). "
                    + "O filamento necessário é reservado no stock e os portes são calculados como numa encomenda normal.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Encomenda criada (estado PENDING_PAYMENT)"),
            @ApiResponse(responseCode = "400", description = "Sem nome ou contacto, sem produtos, quantidade inválida ou cor de outro material"),
            @ApiResponse(responseCode = "404", description = "Produto, material ou cor não encontrados"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente para um dos produtos (nada é guardado)")
    })
    public OrderResponse create(@Valid @RequestBody GuestOrderRequest request) {
        return orderService.createForGuest(request);
    }

    /**
     * Simula o pagamento de uma encomenda de convidado ({@code POST /orders/guest/{id}/payment}).
     *
     * @param id      identificador da encomenda
     * @param request email ou telefone usado na encomenda
     * @return encomenda paga
     */
    @PostMapping("/{id}/payment")
    @Operation(summary = "Pagar encomenda de convidado (simulado)",
            description = "É preciso indicar o email ou o telemóvel usado na encomenda. "
                    + "Marca a encomenda como paga (PENDING_PAYMENT → PAID). Não há cobrança real.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encomenda paga"),
            @ApiResponse(responseCode = "400", description = "Contacto em falta"),
            @ApiResponse(responseCode = "404", description = "Encomenda não existe ou o contacto não corresponde"),
            @ApiResponse(responseCode = "409", description = "A encomenda já não está por pagar")
    })
    public OrderResponse pay(@Parameter(description = "Id da encomenda", example = "1")
                             @PathVariable Integer id,
                             @Valid @RequestBody GuestPaymentRequest request) {
        return orderService.payAsGuest(id, request);
    }
}