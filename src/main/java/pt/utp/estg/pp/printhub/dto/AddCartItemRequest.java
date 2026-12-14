package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Dados para adicionar um produto ao carrinho (também usado nas linhas de uma encomenda de convidado).
 *
 * @param productId  identificador do produto do catálogo
 * @param materialId identificador do material escolhido
 * @param colorId    identificador da cor escolhida (tem de pertencer ao material)
 * @param quantity   quantidade pretendida, entre 1 e 10
 */
@Schema(description = "Produto a adicionar ao carrinho (ou a incluir numa encomenda de convidado)")
public record AddCartItemRequest(
        @Schema(description = "Id do produto do catálogo", example = "1")
        @NotNull Integer productId,

        @Schema(description = "Id do material escolhido", example = "1")
        @NotNull Integer materialId,

        @Schema(description = "Id da cor escolhida (tem de pertencer ao material)", example = "1")
        @NotNull Integer colorId,

        @Schema(description = "Quantidade, de 1 a 10", example = "2", minimum = "1", maximum = "10")
        @NotNull @Min(1) @Max(10) Integer quantity
) {
}