package pt.utp.estg.pp.printhub.dto;

import jakarta.validation.constraints.NotNull;
import pt.utp.estg.pp.printhub.model.Role;

/**
 * Novo perfil de um utilizador.
 *
 * @param role CUSTOMER ou ADMIN
 */
public record ChangeRoleRequest(@NotNull Role role) {
}