package pt.utp.estg.pp.printhub.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.utp.estg.pp.printhub.dto.ChangePasswordRequest;
import pt.utp.estg.pp.printhub.dto.UpdateProfileRequest;
import pt.utp.estg.pp.printhub.dto.UserResponse;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.exception.InvalidCredentialsException;
import pt.utp.estg.pp.printhub.exception.InvalidPasswordException;
import pt.utp.estg.pp.printhub.repository.UserRepository;

/**
 * Consulta e alteração dos dados do utilizador com sessão iniciada (RF-003).
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Cria o serviço.
     *
     * @param userRepository  repositório de utilizadores
     * @param passwordEncoder codificador BCrypt das palavras-passe
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Devolve os dados do utilizador.
     *
     * @param userId identificador do utilizador (lido do token)
     * @return dados do utilizador
     * @throws InvalidCredentialsException se o utilizador já não existir
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Integer userId) {
        return UserResponse.from(findUser(userId));
    }

    /**
     * Atualiza o nome, o telefone e a morada. Os campos opcionais vazios são guardados como {@code null}.
     * O email e a palavra-passe não se alteram por aqui.
     *
     * @param userId  identificador do utilizador (lido do token)
     * @param request novos dados do perfil
     * @return dados atualizados
     */
    @Transactional
    public UserResponse updateProfile(Integer userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.setName(request.name().trim());
        user.setPhone(blankToNull(request.phone()));
        user.setAddress(blankToNull(request.address()));
        return UserResponse.from(user);
    }

    /**
     * Altera a palavra-passe, depois de confirmar a palavra-passe atual.
     *
     * @param userId  identificador do utilizador (lido do token)
     * @param request palavra-passe atual e nova palavra-passe
     * @throws InvalidPasswordException se a palavra-passe atual estiver errada ou a nova for igual à atual (código 400)
     */
    @Transactional
    public void changePassword(Integer userId, ChangePasswordRequest request) {
        User user = findUser(userId);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException("A palavra-passe atual está incorreta.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException("A nova palavra-passe tem de ser diferente da atual.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }


    /**
     * Carrega o utilizador indicado no token.
     *
     * @param userId identificador do utilizador
     * @return o utilizador
     * @throws InvalidCredentialsException se o utilizador não existir
     */
    private User findUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("Sessão inválida."));
    }

    /**
     * Guarda campos opcionais vazios como {@code null}, em vez de texto em branco.
     *
     * @param value valor recebido
     * @return o valor sem espaços nas pontas, ou {@code null} se estiver vazio
     */
    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}