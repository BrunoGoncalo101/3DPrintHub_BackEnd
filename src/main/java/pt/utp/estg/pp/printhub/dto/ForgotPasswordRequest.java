package pt.utp.estg.pp.printhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Pedido de recuperação da palavra-passe.
 *
 * @param email email da conta
 */
public record ForgotPasswordRequest(
        @NotBlank @Email String email
) {
}