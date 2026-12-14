package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pt.utp.estg.pp.printhub.model.Role;

import java.time.LocalDateTime;

/**
 * Conta de um utilizador da plataforma (tabela {@code utilizadores}).
 * <p>
 * O email é único e guardado em minúsculas. A palavra-passe nunca é guardada em texto simples, apenas o hash BCrypt.
 */
@Entity
@Table(name = "utilizadores")
public class User {

    /**
     * O identificador do utilizador.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * O nome do utilizador.
     */
    @Column(name = "nome", nullable = false, length = 100)
    private String name;

    /**
     * O email, único e em minúsculas.
     */
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /**
     * O hash BCrypt da palavra-passe.
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * O perfil (CUSTOMER ou ADMIN).
     */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "perfil", nullable = false, length = 20)
    private Role role;

    /**
     * O telefone (opcional).
     */
    @Column(name = "telefone", length = 20)
    private String phone;

    /**
     * A morada (opcional).
     */
    @Column(name = "morada")
    private String address;

    /**
     * Se a conta está ativa ({@code false} se foi bloqueada por um administrador).
     */
    @Column(name = "ativo", nullable = false)
    private Boolean active = true;

    /**
     * A data de aceitação dos termos de utilização (RGPD).
     */
    @Column(name = "termos_aceites_em", nullable = false)
    private LocalDateTime termsAcceptedAt;

    /**
     * A data de criação da conta.
     */
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * O hash SHA-256 do token de recuperação da palavra-passe, ou {@code null}.
     */
    @Column(name = "reset_token_hash", length = 64, unique = true)
    private String resetTokenHash;

    /**
     * A data de expiração do token de recuperação, ou {@code null}.
     */
    @Column(name = "reset_token_expira_em")
    private LocalDateTime resetTokenExpiresAt;

    /**
     * Construtor vazio, exigido pelo JPA.
     */
    public User() {
    }

    /**
     * Devolve o identificador do utilizador.
     *
     * @return o identificador do utilizador
     */
    public Integer getId() {
        return id;
    }

    /**
     * Define o identificador do utilizador.
     *
     * @param id o identificador do utilizador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Devolve o hash SHA-256 do token de recuperação da palavra-passe, ou {@code null}.
     *
     * @return o hash SHA-256 do token de recuperação da palavra-passe, ou {@code null}
     */
    public String getResetTokenHash() {
        return resetTokenHash;
    }

    /**
     * Define o hash SHA-256 do token de recuperação da palavra-passe, ou {@code null}.
     *
     * @param resetTokenHash o hash SHA-256 do token de recuperação da palavra-passe, ou {@code null}
     */
    public void setResetTokenHash(String resetTokenHash) {
        this.resetTokenHash = resetTokenHash;
    }

    /**
     * Devolve a data de expiração do token de recuperação, ou {@code null}.
     *
     * @return a data de expiração do token de recuperação, ou {@code null}
     */
    public LocalDateTime getResetTokenExpiresAt() {
        return resetTokenExpiresAt;
    }

    /**
     * Define a data de expiração do token de recuperação, ou {@code null}.
     *
     * @param resetTokenExpiresAt a data de expiração do token de recuperação, ou {@code null}
     */
    public void setResetTokenExpiresAt(LocalDateTime resetTokenExpiresAt) {
        this.resetTokenExpiresAt = resetTokenExpiresAt;
    }

    /**
     * Devolve o nome do utilizador.
     *
     * @return o nome do utilizador
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome do utilizador.
     *
     * @param name o nome do utilizador
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Devolve o email, único e em minúsculas.
     *
     * @return o email, único e em minúsculas
     */
    public String getEmail() {
        return email;
    }

    /**
     * Define o email, único e em minúsculas.
     *
     * @param email o email, único e em minúsculas
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Devolve o hash BCrypt da palavra-passe.
     *
     * @return o hash BCrypt da palavra-passe
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Define o hash BCrypt da palavra-passe.
     *
     * @param passwordHash o hash BCrypt da palavra-passe
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Devolve o perfil (CUSTOMER ou ADMIN).
     *
     * @return o perfil (CUSTOMER ou ADMIN)
     */
    public Role getRole() {
        return role;
    }

    /**
     * Define o perfil (CUSTOMER ou ADMIN).
     *
     * @param role o perfil (CUSTOMER ou ADMIN)
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Devolve o telefone (opcional).
     *
     * @return o telefone (opcional)
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Define o telefone (opcional).
     *
     * @param phone o telefone (opcional)
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Devolve a morada (opcional).
     *
     * @return a morada (opcional)
     */
    public String getAddress() {
        return address;
    }

    /**
     * Define a morada (opcional).
     *
     * @param address a morada (opcional)
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Devolve se a conta está ativa ({@code false} se foi bloqueada por um administrador).
     *
     * @return se a conta está ativa ({@code false} se foi bloqueada por um administrador)
     */
    public Boolean getActive() {
        return active;
    }

    /**
     * Define se a conta está ativa ({@code false} se foi bloqueada por um administrador).
     *
     * @param active se a conta está ativa ({@code false} se foi bloqueada por um administrador)
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Devolve a data de aceitação dos termos de utilização (RGPD).
     *
     * @return a data de aceitação dos termos de utilização (RGPD)
     */
    public LocalDateTime getTermsAcceptedAt() {
        return termsAcceptedAt;
    }

    /**
     * Define a data de aceitação dos termos de utilização (RGPD).
     *
     * @param termsAcceptedAt a data de aceitação dos termos de utilização (RGPD)
     */
    public void setTermsAcceptedAt(LocalDateTime termsAcceptedAt) {
        this.termsAcceptedAt = termsAcceptedAt;
    }

    /**
     * Devolve a data de criação da conta.
     *
     * @return a data de criação da conta
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Define a data de criação da conta.
     *
     * @param createdAt a data de criação da conta
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}