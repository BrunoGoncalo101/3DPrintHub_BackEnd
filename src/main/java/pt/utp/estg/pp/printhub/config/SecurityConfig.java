package pt.utp.estg.pp.printhub.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import pt.utp.estg.pp.printhub.exception.SecurityErrorHandler;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Configuração do Spring Security com autenticação por token JWT (sem sessões no servidor).
 * <ul>
 *   <li>Públicos: documentação da API, {@code /auth/**}, consulta do catálogo (GET) e compra como convidado.</li>
 *   <li>Só administradores: {@code /admin/**} e as operações PATCH de {@code /custom-requests/**}.</li>
 *   <li>Todas as outras rotas exigem sessão iniciada.</li>
 * </ul>
 * As respostas 401 e 403 seguem o formato de erro comum da API ({@link SecurityErrorHandler}).
 */
@Configuration
public class SecurityConfig {

    /**
     * Define as regras de acesso, o CORS, a política sem sessões e a validação dos tokens JWT.
     * <p>
     * A proteção CSRF é desativada porque a API não usa cookies de sessão: cada pedido é
     * autenticado apenas pelo token no cabeçalho {@code Authorization}.
     *
     * @param http                   configuração HTTP do Spring Security
     * @param securityErrorHandler   gera as respostas 401 e 403 no formato JSON da API
     * @param activeUserJwtConverter valida a conta e obtém o perfil a partir da base de dados
     * @return a cadeia de filtros de segurança da aplicação
     * @throws Exception se a configuração não puder ser construída
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityErrorHandler securityErrorHandler,
                                                   ActiveUserJwtConverter activeUserJwtConverter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Pedidos do browser vindos do front-end (configuração em corsConfigurationSource)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Documentação da API e página de erro
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        // Registo e login
                        .requestMatchers("/auth/**").permitAll()
                        // Compra sem conta
                        .requestMatchers(HttpMethod.POST, "/orders/guest", "/orders/guest/**").permitAll()
                        // Catálogo público (só leitura)
                        .requestMatchers(HttpMethod.GET,
                                "/products/**",
                                "/categories/**",
                                "/materials/**",
                                "/colors/**",
                                "/images/**"
                        ).permitAll()
                        // Administração: só ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/custom-requests/**").hasRole("ADMIN")
                        // Tudo o resto exige sessão iniciada
                        .anyRequest().authenticated())
                // Respostas 401 e 403 no formato comum da API
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(activeUserJwtConverter))
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler));
        return http.build();
    }

    /**
     * Endereços do front-end que podem chamar a API a partir do browser (CORS).
     * <p>
     * Os endereços são lidos da variável de ambiente {@code CORS_ALLOWED_ORIGINS}, separados por vírgulas,
     * o que permite usar o front-end local e o publicado no Azure sem alterar o código.
     *
     * @param allowedOrigins origens autorizadas, separadas por vírgulas
     * @return configuração de CORS aplicada a todas as rotas
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Codificador das palavras-passe com o algoritmo BCrypt (hash com salt aleatório).
     *
     * @return codificador BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Chave simétrica usada para assinar e validar os tokens JWT (HMAC-SHA256).
     *
     * @param secret valor da variável de ambiente {@code JWT_SECRET} (mínimo de 32 caracteres)
     * @return chave secreta HmacSHA256
     */
    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /**
     * Codificador que assina os tokens JWT emitidos no login.
     *
     * @param jwtSecretKey chave secreta partilhada
     * @return codificador JWT
     */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    /**
     * Descodificador que valida a assinatura HS256 e a data de expiração dos tokens recebidos.
     *
     * @param jwtSecretKey chave secreta partilhada
     * @return descodificador JWT
     */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }
}