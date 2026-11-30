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
 * Transforma o token num utilizador autenticado, confirmando na base de dados que a conta
 * existe e está ativa. O perfil (CUSTOMER ou ADMIN) é lido da base de dados, pelo que
 * bloqueios e alterações de perfil têm efeito imediato, mesmo com tokens já emitidos.
 */
@Component
public class ActiveUserJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;

    public ActiveUserJwtConverter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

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

    private User findUser(String subject) {
        try {
            return userRepository.findById(Integer.valueOf(subject))
                    .orElseThrow(() -> new InvalidBearerTokenException(SecurityMessages.INVALID_SESSION));
        } catch (NumberFormatException e) {
            throw new InvalidBearerTokenException(SecurityMessages.INVALID_SESSION);
        }
    }
}