package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Dados para o convidado pagar a sua encomenda.
 *
 * @param contact email ou telefone usado ao criar a encomenda (serve para confirmar que a encomenda é sua)
 */
@Schema(description = "Confirmação do convidado para pagar a encomenda")
public record GuestPaymentRequest(
        @Schema(description = "O email ou telefone usado ao criar a encomenda", example = "joao.silva@example.com")
        @NotBlank String contact
) {
}