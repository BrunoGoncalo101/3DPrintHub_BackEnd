package pt.utp.estg.pp.printhub.dto;

import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.Role;

import java.time.LocalDateTime;

/**
 * Dados de um utilizador devolvidos pela API. Nunca inclui a palavra-passe.
 *
 * @param id        identificador
 * @param name      nome
 * @param email     email
 * @param role      perfil
 * @param phone     telefone
 * @param address   morada
 * @param createdAt data de criação da conta
 */
public record UserResponse(
        Integer id,
        String name,
        String email,
        Role role,
        String phone,
        String address,
        LocalDateTime createdAt
) {

    /**
     * Converte a entidade em DTO.
     *
     * @param user utilizador
     * @return dados do utilizador
     */
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                user.getAddress(),
                user.getCreatedAt()
        );
    }
}
