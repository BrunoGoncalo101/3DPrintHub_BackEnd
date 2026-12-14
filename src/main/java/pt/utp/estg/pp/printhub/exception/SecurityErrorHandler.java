package pt.utp.estg.pp.printhub.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Respostas 401 e 403 no formato comum da API: {@code {"error": "mensagem", "code": 401}}.
 * <p>
 * Estes erros são decididos pelos filtros do Spring Security, antes de o pedido chegar a um controller,
 * por isso não passam pelo {@link GlobalExceptionHandler}.
 */
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    /**
     * Responde a pedidos não autenticados.
     * <ul>
     *   <li>403: token válido, mas de uma conta bloqueada pelo administrador.</li>
     *   <li>401: pedido sem token, ou com token inválido ou expirado.</li>
     * </ul>
     *
     * @param request   pedido HTTP
     * @param response  resposta HTTP
     * @param exception motivo da falha de autenticação
     * @throws IOException se não for possível escrever a resposta
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        // Conta bloqueada: o utilizador é conhecido, mas não tem acesso
        if (exception instanceof DisabledException) {
            write(response, HttpStatus.FORBIDDEN, SecurityMessages.ACCOUNT_BLOCKED);
            return;
        }

        String message = (exception instanceof OAuth2AuthenticationException)
                ? SecurityMessages.INVALID_SESSION
                : SecurityMessages.AUTHENTICATION_REQUIRED;
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        write(response, HttpStatus.UNAUTHORIZED, message);
    }

    /**
     * Responde com 403 a pedidos com sessão válida, mas sem permissão (por exemplo, um cliente numa rota {@code /admin}).
     *
     * @param request   pedido HTTP
     * @param response  resposta HTTP
     * @param exception motivo da recusa
     * @throws IOException se não for possível escrever a resposta
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        write(response, HttpStatus.FORBIDDEN, SecurityMessages.ACCESS_DENIED);
    }

    /**
     * Escreve a resposta de erro em JSON.
     *
     * @param response resposta HTTP
     * @param status   código HTTP
     * @param message  mensagem de erro
     * @throws IOException se não for possível escrever a resposta
     */
    private static void write(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"" + message + "\",\"code\":" + status.value() + "}");
    }
}