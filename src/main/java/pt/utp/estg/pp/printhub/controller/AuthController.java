package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.*;
import pt.utp.estg.pp.printhub.service.AuthService;
import pt.utp.estg.pp.printhub.service.PasswordResetService;

/** Endpoints de autenticação: registo (e login, na próxima tarefa). */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Registo, início de sessão e recuperação de palavra-passe")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registar conta", description = "Cria uma nova conta de cliente com validação de e-mail único e aceitação de termos.")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sessão", description = "Autentica o utilizador por e-mail e palavra-passe e devolve o token JWT.")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Pedir recuperação de palavra-passe", description = "Gera um token de recuperação e envia instruções para o e-mail indicado.")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return new MessageResponse("Se o email estiver registado, vai receber um link para redefinir a palavra-passe.");
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefinir palavra-passe", description = "Define uma nova palavra-passe utilizando o token de recuperação válido.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
    }
}
