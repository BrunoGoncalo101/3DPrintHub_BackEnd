package pt.utp.estg.pp.printhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Dados enviados pelo front-end para iniciar sessão.
 *
 * @param email    email da conta
 * @param password palavra-passe
 */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
}
