package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.*;
import pt.utp.estg.pp.printhub.service.AuthService;
import pt.utp.estg.pp.printhub.service.PasswordResetService;

/**
 * Endpoints públicos de autenticação: registo, login e recuperação da palavra-passe (RF-001, RF-002 e RF-004).
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Registo, início de sessão e recuperação de palavra-passe")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    /**
     * Cria o controller.
     *
     * @param authService          serviço de registo e login
     * @param passwordResetService serviço de recuperação da palavra-passe
     */
    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    /**
     * Cria uma conta de cliente.
     *
     * @param request dados do registo, validados com Bean Validation
     * @return dados da conta criada, sem a palavra-passe (código 201)
     */
    @PostMapping("/register")
    @Operation(summary = "Registar conta", description = "Cria uma nova conta de cliente com validação de e-mail único e aceitação de termos.")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * Inicia sessão e devolve o token JWT.
     *
     * @param request email e palavra-passe
     * @return token JWT, tipo, validade em segundos e dados do utilizador
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sessão", description = "Autentica o utilizador por e-mail e palavra-passe e devolve o token JWT.")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * Pede a recuperação da palavra-passe. A resposta é sempre a mesma, exista ou não o email,
     * para não revelar que contas estão registadas.
     *
     * @param request email da conta
     * @return mensagem genérica (código 202)
     */
    @PostMapping("/forgot-password")
    @Operation(summary = "Pedir recuperação de palavra-passe", description = "Gera um token de recuperação e envia instruções para o e-mail indicado.")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return new MessageResponse("Se o email estiver registado, vai receber um link para redefinir a palavra-passe.");
    }

    /**
     * Define uma nova palavra-passe com o token recebido por email (código 204).
     *
     * @param request token de recuperação e nova palavra-passe
     */
    @PostMapping("/reset-password")
    @Operation(summary = "Redefinir palavra-passe", description = "Define uma nova palavra-passe utilizando o token de recuperação válido.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
    }
}
