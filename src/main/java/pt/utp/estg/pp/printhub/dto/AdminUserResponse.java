package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.Role;

import java.time.LocalDateTime;

/** Utilizador visto pelo administrador: inclui o estado da conta. */
public record AdminUserResponse(
        Integer id,
        String name,
        String email,
        Role role,
        Boolean active,
        LocalDateTime createdAt
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.getActive(), user.getCreatedAt());
    }
}