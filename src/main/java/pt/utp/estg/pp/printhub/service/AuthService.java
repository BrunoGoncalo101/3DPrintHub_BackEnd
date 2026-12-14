package pt.utp.estg.pp.printhub.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.utp.estg.pp.printhub.dto.LoginRequest;
import pt.utp.estg.pp.printhub.dto.LoginResponse;
import pt.utp.estg.pp.printhub.dto.RegisterRequest;
import pt.utp.estg.pp.printhub.dto.UserResponse;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.exception.AccountBlockedException;
import pt.utp.estg.pp.printhub.exception.EmailAlreadyExistsException;
import pt.utp.estg.pp.printhub.exception.InvalidCredentialsException;
import pt.utp.estg.pp.printhub.model.Role;
import pt.utp.estg.pp.printhub.repository.UserRepository;

import java.time.LocalDateTime;

/**
 * Registo de clientes e login com emissão de token JWT (RF-001 e RF-002).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * Cria o serviço.
     *
     * @param userRepository  repositório de utilizadores
     * @param passwordEncoder codificador BCrypt das palavras-passe
     * @param tokenService    serviço que gera os tokens JWT
     */
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /**
     * Regista um novo cliente.
     * <p>
     * O email é guardado em minúsculas, para que variações de maiúsculas não originem contas duplicadas,
     * e a palavra-passe é guardada encriptada com BCrypt. A conta fica sempre com o perfil CUSTOMER.
     *
     * @param request dados do registo
     * @return dados da conta criada
     * @throws EmailAlreadyExistsException se o email já estiver registado (código 409)
     */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(Role.CUSTOMER);
        user.setActive(true);
        user.setTermsAcceptedAt(now);
        user.setCreatedAt(now);

        return UserResponse.from(userRepository.save(user));
    }

    /**
     * Valida as credenciais e emite um token JWT.
     * <p>
     * Se o email não existir ou a palavra-passe estiver errada, a mensagem é a mesma nos dois casos,
     * para não revelar que emails estão registados.
     *
     * @param request email e palavra-passe
     * @return token JWT e dados do utilizador
     * @throws InvalidCredentialsException se as credenciais estiverem erradas (código 401)
     * @throws AccountBlockedException     se a conta estiver bloqueada (código 403)
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        // Conta bloqueada pelo administrador: credenciais certas, mas sem acesso
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new AccountBlockedException();
        }

        String token = tokenService.generateToken(user);
        return new LoginResponse(token, "Bearer", tokenService.getExpirationSeconds(), UserResponse.from(user));
    }
}
