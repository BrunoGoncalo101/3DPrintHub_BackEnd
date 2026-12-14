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
import pt.utp.estg.pp.printhub.dto.AddCartItemRequest;
import pt.utp.estg.pp.printhub.dto.CartResponse;
import pt.utp.estg.pp.printhub.dto.UpdateCartItemRequest;
import pt.utp.estg.pp.printhub.service.CartService;

/**
 * Controlador REST do carrinho de compras ({@code /cart}).
 * <p>
 * Só pode ser usado por clientes com sessão iniciada: o cliente é identificado
 * pelo token JWT, por isso cada um só acede ao seu próprio carrinho.
 */
@RestController
@RequestMapping("/cart")
@Tag(name = "Carrinho", description = "Gerir o carrinho do cliente com sessão iniciada")
public class CartController {

    private final CartService cartService;

    /**
     * Construtor com injeção de dependências.
     *
     * @param cartService serviço com a lógica do carrinho
     */
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Devolve o carrinho do cliente ({@code GET /cart}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @return itens do carrinho e total
     */
    @GetMapping
    @Operation(summary = "Ver o carrinho",
            description = "Devolve os itens do carrinho do cliente, o subtotal de cada linha e o total.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrinho (pode vir vazio)"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada")
    })
    public CartResponse getCart(@AuthenticationPrincipal Jwt jwt) {
        return cartService.getCart(currentUserId(jwt));
    }

    /**
     * Adiciona um produto ao carrinho ({@code POST /cart/items}). Responde 201.
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param request produto, material, cor e quantidade
     * @return carrinho atualizado
     */
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adicionar ao carrinho",
            description = "Se o produto já estiver no carrinho com o mesmo material e cor, soma a quantidade (máx. 10). "
                    + "A cor tem de pertencer ao material escolhido.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Item adicionado; devolve o carrinho atualizado"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida, total acima de 10 ou cor de outro material"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "404", description = "Produto (ou produto inativo), material ou cor não encontrados")
    })
    public CartResponse addItem(@AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody AddCartItemRequest request) {
        return cartService.addItem(currentUserId(jwt), request);
    }

    /**
     * Altera a quantidade de um item do carrinho ({@code PATCH /cart/items/{id}}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param id      identificador do item do carrinho
     * @param request nova quantidade
     * @return carrinho atualizado
     */
    @PatchMapping("/items/{id}")
    @Operation(summary = "Alterar quantidade",
            description = "Muda a quantidade de um item do carrinho do próprio cliente (1 a 10).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quantidade alterada; devolve o carrinho atualizado"),
            @ApiResponse(responseCode = "400", description = "Quantidade em falta ou fora do intervalo 1 a 10"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "404", description = "Item não existe ou pertence a outro cliente")
    })
    public CartResponse updateQuantity(@AuthenticationPrincipal Jwt jwt,
                                       @Parameter(description = "Id do item do carrinho", example = "1")
                                       @PathVariable Integer id,
                                       @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateQuantity(currentUserId(jwt), id, request);
    }

    /**
     * Remove um item do carrinho ({@code DELETE /cart/items/{id}}).
     *
     * @param jwt token do utilizador com sessão iniciada
     * @param id identificador do item do carrinho
     * @return carrinho atualizado
     */
    @DeleteMapping("/items/{id}")
    @Operation(summary = "Remover do carrinho",
            description = "Remove um item do carrinho do próprio cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item removido; devolve o carrinho atualizado"),
            @ApiResponse(responseCode = "401", description = "Sem sessão iniciada"),
            @ApiResponse(responseCode = "404", description = "Item não existe ou pertence a outro cliente")
    })
    public CartResponse removeItem(@AuthenticationPrincipal Jwt jwt,
                                   @Parameter(description = "Id do item do carrinho", example = "1")
                                   @PathVariable Integer id) {
        return cartService.removeItem(currentUserId(jwt), id);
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