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

/**
 * Perfil do utilizador com sessão iniciada (RF-003). O utilizador é sempre identificado pelo token,
 * pelo que cada pessoa só consegue ver e alterar os seus próprios dados.
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Utilizador", description = "Consulta e atualização dos dados e palavra-passe do próprio utilizador autenticado")
public class UserController {

    private final UserService userService;

    /**
     * Cria o controller.
     *
     * @param userService serviço de perfil do utilizador
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Devolve os dados do utilizador autenticado.
     *
     * @param jwt token do pedido
     * @return dados do utilizador
     */
    @GetMapping("/me")
    @Operation(summary = "Consultar perfil próprio", description = "Devolve os dados da conta do utilizador atualmente autenticado.")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrentUser(userId(jwt));
    }

    /**
     * Atualiza o nome, o telefone e a morada do utilizador autenticado.
     *
     * @param jwt     token do pedido
     * @param request novos dados do perfil
     * @return dados atualizados
     */
    @PutMapping("/me")
    @Operation(summary = "Atualizar perfil próprio", description = "Atualiza os dados pessoais (nome, telefone, morada) do utilizador autenticado.")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(userId(jwt), request);
    }

    /**
     * Altera a palavra-passe do utilizador autenticado, mediante a confirmação da atual (código 204).
     *
     * @param jwt     token do pedido
     * @param request palavra-passe atual e nova palavra-passe
     */
    @PutMapping("/me/password")
    @Operation(summary = "Alterar palavra-passe", description = "Altera a palavra-passe da conta mediante validação da palavra-passe atual.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId(jwt), request);
    }

    /**
     * Lê o identificador do utilizador do {@code subject} do token.
     *
     * @param jwt token do pedido
     * @return identificador do utilizador
     */
    private static Integer userId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
}