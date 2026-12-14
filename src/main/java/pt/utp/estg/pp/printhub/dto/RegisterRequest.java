package pt.utp.estg.pp.printhub.dto;

import jakarta.validation.constraints.*;

/**
 * Dados enviados pelo front-end para criar uma conta de cliente.
 *
 * @param name          nome (obrigatório, até 100 caracteres)
 * @param email         email (obrigatório e com formato válido)
 * @param password      palavra-passe (entre 8 e 72 caracteres; o BCrypt ignora o que passar de 72)
 * @param phone         telefone (opcional)
 * @param acceptedTerms aceitação dos termos de utilização, obrigatória (RGPD)
 */
public record RegisterRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 20) String phone,
        @AssertTrue(message = "Os termos têm de ser aceites") boolean acceptedTerms
) {
}
