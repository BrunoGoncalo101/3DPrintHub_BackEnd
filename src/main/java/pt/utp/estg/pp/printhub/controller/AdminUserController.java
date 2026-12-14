package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.AdminUserResponse;
import pt.utp.estg.pp.printhub.dto.ChangeRoleRequest;
import pt.utp.estg.pp.printhub.service.AdminUserService;

import java.util.List;

/**
 * Gestão de utilizadores pelo administrador (RF-022): listar, bloquear, desbloquear e alterar o perfil.
 * <p>
 * Protegido por {@code /admin/**} no {@link pt.utp.estg.pp.printhub.config.SecurityConfig}.
 */
@RestController
@RequestMapping("/admin/users")
@Tag(name = "Admin - Utilizadores", description = "Listagem, bloqueio e alteração de perfis de utilizadores (só administradores)")
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * Cria o controller.
     *
     * @param adminUserService serviço de gestão de utilizadores
     */
    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * Lista todas as contas, ordenadas pelo identificador.
     *
     * @return contas com o perfil e o estado
     */
    @GetMapping
    @Operation(summary = "Listar utilizadores", description = "Devolve a lista de contas registadas, perfis e estado de ativação.")
    public List<AdminUserResponse> list() {
        return adminUserService.listUsers();
    }

    /**
     * Bloqueia uma conta. O administrador não pode bloquear a sua própria conta (código 409).
     *
     * @param jwt token do administrador
     * @param id  identificador da conta a bloquear
     * @return conta atualizada
     */
    @PatchMapping("/{id}/block")
    @Operation(summary = "Bloquear utilizador", description = "Suspende o acesso de um utilizador à plataforma.")
    public AdminUserResponse block(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        return adminUserService.block(adminId(jwt), id);
    }

    /**
     * Desbloqueia uma conta.
     *
     * @param id identificador da conta a desbloquear
     * @return conta atualizada
     */
    @PatchMapping("/{id}/unblock")
    @Operation(summary = "Desbloquear utilizador", description = "Reativa uma conta de utilizador previamente bloqueada.")
    public AdminUserResponse unblock(@PathVariable Integer id) {
        return adminUserService.unblock(id);
    }

    /**
     * Altera o perfil de uma conta entre CUSTOMER e ADMIN. O administrador não pode alterar o seu
     * próprio perfil (código 409).
     *
     * @param jwt     token do administrador
     * @param id      identificador da conta
     * @param request novo perfil
     * @return conta atualizada
     */
    @PatchMapping("/{id}/profile")
    @Operation(summary = "Alterar perfil do utilizador", description = "Promove ou altera o papel (CLIENT / ADMIN) de um utilizador.")
    public AdminUserResponse changeRole(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id,
                                        @Valid @RequestBody ChangeRoleRequest request) {
        return adminUserService.changeRole(adminId(jwt), id, request.role());
    }

    /**
     * Lê o identificador do administrador do {@code subject} do token.
     *
     * @param jwt token do pedido
     * @return identificador do administrador
     */
    private static Integer adminId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
}