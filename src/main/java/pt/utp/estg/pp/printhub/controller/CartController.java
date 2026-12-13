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

@RestController
@RequestMapping("/cart")
@Tag(name = "Carrinho", description = "Gerir o carrinho do cliente com sessão iniciada")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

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

    /** Lê o id do utilizador a partir do token. Sem token, responde 401. */
    private Integer currentUserId(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É preciso iniciar sessão.");
        }
        return Integer.valueOf(jwt.getSubject());
    }
}