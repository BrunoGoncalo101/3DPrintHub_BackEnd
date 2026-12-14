package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.User;

import java.util.Optional;

/**
 * Acesso à tabela {@code utilizadores}.
 */
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Indica se já existe uma conta com o email.
     *
     * @param email email em minúsculas
     * @return {@code true} se o email já estiver registado
     */
    boolean existsByEmail(String email);

    /**
     * Procura uma conta pelo email.
     *
     * @param email email em minúsculas
     * @return a conta, se existir
     */
    Optional<User> findByEmail(String email);

    /**
     * Procura a conta que pediu a recuperação da palavra-passe.
     *
     * @param resetTokenHash hash SHA-256 do token recebido
     * @return a conta, se existir
     */
    Optional<User> findByResetTokenHash(String resetTokenHash);
}
