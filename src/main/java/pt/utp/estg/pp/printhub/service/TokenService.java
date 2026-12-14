package pt.utp.estg.pp.printhub.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import pt.utp.estg.pp.printhub.entity.User;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Gera os tokens JWT entregues no login, assinados com HS256.
 */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final long expirationHours;

    /**
     * Cria o serviço.
     *
     * @param jwtEncoder      codificador que assina os tokens
     * @param expirationHours validade dos tokens, em horas (propriedade {@code app.jwt.expiration-hours})
     */
    public TokenService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration-hours}") long expirationHours) {
        this.jwtEncoder = jwtEncoder;
        this.expirationHours = expirationHours;
    }

    /**
     * Gera um token para o utilizador. O {@code subject} é o identificador do utilizador e o token
     * inclui ainda o email e o perfil.
     *
     * @param user utilizador autenticado
     * @return token JWT assinado
     */
    public String generateToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("printhub")
                .issuedAt(now)
                .expiresAt(now.plus(expirationHours, ChronoUnit.HOURS))
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /**
     * Devolve a validade dos tokens em segundos, enviada ao front-end na resposta do login.
     *
     * @return validade em segundos
     */
    public long getExpirationSeconds() {
        return expirationHours * 3600;
    }
}
