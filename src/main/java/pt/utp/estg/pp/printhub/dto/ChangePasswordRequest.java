package pt.utp.estg.pp.printhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Pedido de alteração da palavra-passe: exige a atual para confirmar a identidade.
 *
 * @param currentPassword palavra-passe atual
 * @param newPassword     nova palavra-passe (entre 8 e 72 caracteres)
 */
public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword
) {
}