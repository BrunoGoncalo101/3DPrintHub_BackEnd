package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Dados de uma encomenda feita sem conta (convidado).
 * É obrigatório indicar pelo menos um contacto: email ou telefone.
 *
 * @param name            nome de quem encomenda
 * @param shippingAddress morada de entrega
 * @param email           email de contacto (opcional se houver telefone)
 * @param phone           telefone de contacto (opcional se houver email)
 * @param items           produtos a encomendar (1 a 20 linhas)
 */
@Schema(description = "Dados de uma encomenda feita sem conta (convidado). É obrigatório indicar email ou telefone.")
public record GuestOrderRequest(
        @Schema(description = "Nome de quem encomenda", example = "João Silva", maxLength = 100)
        @NotBlank @Size(max = 100) String name,

        @Schema(description = "Morada de envio", example = "Rua do Curral 123, 4610-156 Felgueiras", maxLength = 255)
        @NotBlank @Size(max = 255) String shippingAddress,

        @Schema(description = "Email de contacto (opcional se houver telefone)", example = "joao.silva@example.com", maxLength = 150)
        @Email @Size(max = 150) String email,

        @Schema(description = "Telefone de contacto (opcional se houver email)", example = "912345678", maxLength = 20)
        @Size(max = 20) String phone,

        @Schema(description = "Produtos a encomendar (1 a 20 linhas)")
        @NotEmpty @Size(max = 20) List<@Valid AddCartItemRequest> items
) {
}