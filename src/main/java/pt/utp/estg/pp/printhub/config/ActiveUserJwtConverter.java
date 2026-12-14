package pt.utp.estg.pp.printhub.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.exception.SecurityMessages;
import pt.utp.estg.pp.printhub.repository.UserRepository;

import java.util.List;

/**
 * Transforma um token JWT válido num utilizador autenticado, confirmando na base de dados
 * que a conta existe e está ativa.
 * <p>
 * O perfil (CUSTOMER ou ADMIN) é lido da base de dados e não do token. Assim, o bloqueio de uma
 * conta e a alteração de perfil têm efeito imediato, mesmo com tokens emitidos antes da alteração.
 */
@Component
public class ActiveUserJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;

    /**
     * Cria o conversor.
     *
     * @param userRepository repositório usado para carregar o utilizador indicado no token
     */
    public ActiveUserJwtConverter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Converte o token num {@link JwtAuthenticationToken} com a permissão {@code ROLE_<perfil>}.
     *
     * @param jwt token já validado (assinatura e expiração)
     * @return autenticação do utilizador com a permissão do seu perfil atual
     * @throws DisabledException            se a conta estiver bloqueada (resposta 403)
     * @throws InvalidBearerTokenException  se o utilizador do token não existir (resposta 401)
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        User user = findUser(jwt.getSubject());
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new DisabledException(SecurityMessages.ACCOUNT_BLOCKED);
        }
        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    }

    /**
     * Carrega o utilizador cujo identificador está no {@code subject} do token.
     *
     * @param subject identificador do utilizador, em texto
     * @return o utilizador encontrado
     * @throws InvalidBearerTokenException se o identificador for inválido ou o utilizador não existir
     */
    private User findUser(String subject) {
        try {
            return userRepository.findById(Integer.valueOf(subject))
                    .orElseThrow(() -> new InvalidBearerTokenException(SecurityMessages.INVALID_SESSION));
        } catch (NumberFormatException e) {
            throw new InvalidBearerTokenException(SecurityMessages.INVALID_SESSION);
        }
    }
}