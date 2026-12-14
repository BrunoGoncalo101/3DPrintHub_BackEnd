package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Registo de auditoria de uma ação de administração ou crítica (tabela {@code auditoria}).
 * <p>
 * Os registos não são alterados depois de criados, por isso a entidade não tem setters.
 */
@Entity
@Table(name = "auditoria")
public class AuditLog {

    /**
     * O identificador do registo.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * O identificador de quem fez a ação, ou {@code null}.
     */
    @Column(name = "utilizador_id")
    private Integer userId;

    /**
     * O email de quem fez a ação, ou {@code null}.
     */
    @Column(name = "utilizador_email", length = 150)
    private String userEmail;

    /**
     * A ação realizada.
     */
    @Column(name = "acao", nullable = false, length = 150)
    private String action;

    /**
     * A entidade afetada.
     */
    @Column(name = "entidade", nullable = false, length = 50)
    private String entity;

    /**
     * O identificador da entidade afetada, ou {@code null}.
     */
    @Column(name = "entidade_id", length = 50)
    private String entityId;

    /**
     * A descrição da alteração, ou {@code null}.
     */
    @Column(name = "detalhes", length = 500)
    private String details;

    /**
     * A data e hora do registo.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Construtor vazio, exigido pelo JPA.
     */
    protected AuditLog() {
    }

    /**
     * Cria um registo com a data e hora atuais.
     *
     * @param userId    identificador de quem fez a ação, ou {@code null}
     * @param userEmail email de quem fez a ação, ou {@code null}
     * @param action    ação realizada
     * @param entity    entidade afetada
     * @param entityId  identificador da entidade, ou {@code null}
     * @param details   descrição da alteração, ou {@code null}
     */
    public AuditLog(Integer userId, String userEmail, String action, String entity,
                    String entityId, String details) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Devolve o identificador do registo.
     *
     * @return o identificador do registo
     */
    public Long getId() { return id; }
    /**
     * Devolve o identificador de quem fez a ação, ou {@code null}.
     *
     * @return o identificador de quem fez a ação, ou {@code null}
     */
    public Integer getUserId() { return userId; }
    /**
     * Devolve o email de quem fez a ação, ou {@code null}.
     *
     * @return o email de quem fez a ação, ou {@code null}
     */
    public String getUserEmail() { return userEmail; }
    /**
     * Devolve a ação realizada.
     *
     * @return a ação realizada
     */
    public String getAction() { return action; }
    /**
     * Devolve a entidade afetada.
     *
     * @return a entidade afetada
     */
    public String getEntity() { return entity; }
    /**
     * Devolve o identificador da entidade afetada, ou {@code null}.
     *
     * @return o identificador da entidade afetada, ou {@code null}
     */
    public String getEntityId() { return entityId; }
    /**
     * Devolve a descrição da alteração, ou {@code null}.
     *
     * @return a descrição da alteração, ou {@code null}
     */
    public String getDetails() { return details; }
    /**
     * Devolve a data e hora do registo.
     *
     * @return a data e hora do registo
     */
    public LocalDateTime getCreatedAt() { return createdAt; }
}