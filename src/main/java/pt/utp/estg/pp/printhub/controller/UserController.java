package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.ChangePasswordRequest;
import pt.utp.estg.pp.printhub.dto.UpdateProfileRequest;
import pt.utp.estg.pp.printhub.dto.UserResponse;
import pt.utp.estg.pp.printhub.service.UserService;

/** Perfil do utilizador com sessão iniciada (RF-003). */
@RestController
@RequestMapping("/users")
@Tag(name = "Utilizador", description = "Consulta e atualização dos dados e palavra-passe do próprio utilizador autenticado")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar perfil próprio", description = "Devolve os dados da conta do utilizador atualmente autenticado.")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrentUser(userId(jwt));
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar perfil próprio", description = "Atualiza os dados pessoais (nome, telefone, morada) do utilizador autenticado.")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(userId(jwt), request);
    }

    @PutMapping("/me/password")
    @Operation(summary = "Alterar palavra-passe", description = "Altera a palavra-passe da conta mediante validação da palavra-passe atual.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId(jwt), request);
    }

    /** O id do utilizador vai no "subject" do token. */
    private static Integer userId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
}