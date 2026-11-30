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

/** Gestão de utilizadores pelo administrador (RF-022). */
@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    @Transactional
    public AdminUserResponse block(Integer adminId, Integer userId) {
        ensureNotSelf(adminId, userId, "Não pode bloquear a sua própria conta.");
        User user = findUser(userId);
        user.setActive(false);
        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse unblock(Integer userId) {
        User user = findUser(userId);
        user.setActive(true);
        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse changeRole(Integer adminId, Integer userId, Role role) {
        ensureNotSelf(adminId, userId, "Não pode alterar o perfil da sua própria conta.");
        User user = findUser(userId);
        user.setRole(role);
        return AdminUserResponse.from(user);
    }

    private User findUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado."));
    }

    private static void ensureNotSelf(Integer adminId, Integer userId, String message) {
        if (adminId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }
}