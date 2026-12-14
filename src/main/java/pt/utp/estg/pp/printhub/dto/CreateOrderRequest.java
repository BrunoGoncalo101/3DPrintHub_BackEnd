package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados para criar uma encomenda a partir do carrinho do cliente.
 *
 * @param shippingAddress morada de entrega
 */
@Schema(description = "Dados para criar uma encomenda a partir do carrinho")
public record CreateOrderRequest(
        @Schema(description = "Morada de envio", example = "Rua do Curral 123, 4610-156 Felgueiras", maxLength = 255)
        @NotBlank @Size(max = 255) String shippingAddress
) {
}