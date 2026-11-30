package pt.utp.estg.pp.printhub.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.AdminUserResponse;
import pt.utp.estg.pp.printhub.dto.ChangeRoleRequest;
import pt.utp.estg.pp.printhub.service.AdminUserService;

import java.util.List;

/** Gestão de utilizadores pelo administrador (RF-022). Protegido por /admin/** no SecurityConfig. */
@RestController
@RequestMapping("/admin/utilizadores")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<AdminUserResponse> list() {
        return adminUserService.listUsers();
    }

    @PatchMapping("/{id}/bloquear")
    public AdminUserResponse block(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        return adminUserService.block(adminId(jwt), id);
    }

    @PatchMapping("/{id}/desbloquear")
    public AdminUserResponse unblock(@PathVariable Integer id) {
        return adminUserService.unblock(id);
    }

    @PatchMapping("/{id}/perfil")
    public AdminUserResponse changeRole(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id,
                                        @Valid @RequestBody ChangeRoleRequest request) {
        return adminUserService.changeRole(adminId(jwt), id, request.role());
    }

    private static Integer adminId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
}