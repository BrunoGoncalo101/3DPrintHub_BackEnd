package pt.utp.estg.pp.printhub.dto;

/**
 * Resposta do login: o token e os dados do utilizador.
 *
 * @param token     token JWT a enviar no cabeçalho {@code Authorization}
 * @param tokenType tipo do token ({@code Bearer})
 * @param expiresIn validade do token, em segundos
 * @param user      dados do utilizador
 */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}
