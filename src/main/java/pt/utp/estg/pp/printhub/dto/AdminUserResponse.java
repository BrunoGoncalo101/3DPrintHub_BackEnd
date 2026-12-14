package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.Role;

import java.time.LocalDateTime;

/**
 * Utilizador visto pelo administrador: inclui o estado da conta.
 *
 * @param id        identificador
 * @param name      nome
 * @param email     email
 * @param role      perfil
 * @param active    {@code false} se a conta estiver bloqueada
 * @param createdAt data de criação da conta
 */
public record AdminUserResponse(
        Integer id,
        String name,
        String email,
        Role role,
        Boolean active,
        LocalDateTime createdAt
) {
    /**
     * Converte a entidade em DTO.
     *
     * @param user utilizador
     * @return dados da conta para o administrador
     */
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.getActive(), user.getCreatedAt());
    }
}