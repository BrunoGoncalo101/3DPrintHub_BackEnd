package pt.utp.estg.pp.printhub.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.AdminUserResponse;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.Role;
import pt.utp.estg.pp.printhub.repository.UserRepository;

import java.util.List;

/**
 * Gestão de utilizadores pelo administrador (RF-022).
 * <p>
 * Cada bloqueio, desbloqueio e alteração de perfil fica registado na auditoria. O administrador não pode
 * bloquear nem alterar o perfil da sua própria conta, para que a plataforma não fique sem administradores por engano.
 */
@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    /**
     * Cria o serviço.
     *
     * @param userRepository repositório de utilizadores
     * @param auditService   serviço de auditoria
     */
    public AdminUserService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    /**
     * Lista todas as contas, ordenadas pelo identificador.
     *
     * @return contas com o perfil e o estado
     */
    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    /**
     * Bloqueia uma conta. A partir deste momento, o utilizador não consegue iniciar sessão e os
     * tokens que já tinha deixam de ser aceites.
     *
     * @param adminId identificador do administrador que faz o pedido
     * @param userId  identificador da conta a bloquear
     * @return conta atualizada
     * @throws ResponseStatusException 409 se o administrador tentar bloquear a sua própria conta; 404 se a conta não existir
     */
    @Transactional
    public AdminUserResponse block(Integer adminId, Integer userId) {
        ensureNotSelf(adminId, userId, "Não pode bloquear a sua própria conta.");
        User user = findUser(userId);
        user.setActive(false);
        auditService.record("BLOQUEAR_UTILIZADOR", "utilizadores", user.getId(),
                "Conta " + user.getEmail() + " bloqueada.");
        return AdminUserResponse.from(user);
    }

    /**
     * Desbloqueia uma conta.
     *
     * @param userId identificador da conta a desbloquear
     * @return conta atualizada
     * @throws ResponseStatusException 404 se a conta não existir
     */
    @Transactional
    public AdminUserResponse unblock(Integer userId) {
        User user = findUser(userId);
        user.setActive(true);
        auditService.record("DESBLOQUEAR_UTILIZADOR", "utilizadores", user.getId(),
                "Conta " + user.getEmail() + " desbloqueada.");
        return AdminUserResponse.from(user);
    }

    /**
     * Altera o perfil de uma conta. A alteração tem efeito imediato, sem novo login.
     *
     * @param adminId identificador do administrador que faz o pedido
     * @param userId  identificador da conta
     * @param role    novo perfil
     * @return conta atualizada
     * @throws ResponseStatusException 409 se o administrador tentar alterar o seu próprio perfil; 404 se a conta não existir
     */
    @Transactional
    public AdminUserResponse changeRole(Integer adminId, Integer userId, Role role) {
        ensureNotSelf(adminId, userId, "Não pode alterar o perfil da sua própria conta.");
        User user = findUser(userId);
        Role previous = user.getRole();
        user.setRole(role);
        auditService.record("ALTERAR_PERFIL", "utilizadores", user.getId(),
                "Perfil de " + user.getEmail() + " alterado de " + previous + " para " + role + ".");
        return AdminUserResponse.from(user);
    }

    /**
     * Carrega uma conta pelo identificador.
     *
     * @param userId identificador da conta
     * @return a conta
     * @throws ResponseStatusException 404 se a conta não existir
     */
    private User findUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado."));
    }

    /**
     * Impede que o administrador altere a sua própria conta.
     *
     * @param adminId identificador do administrador
     * @param userId  identificador da conta a alterar
     * @param message mensagem de erro
     * @throws ResponseStatusException 409 se as duas contas forem a mesma
     */
    private static void ensureNotSelf(Integer adminId, Integer userId, String message) {
        if (adminId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }
}