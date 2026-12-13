package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nova quantidade de um item do carrinho")
public record UpdateCartItemRequest(
        @Schema(description = "Nova quantidade, de 1 a 10", example = "3", minimum = "1", maximum = "10")
        @NotNull @Min(1) @Max(10) Integer quantity
) {
}