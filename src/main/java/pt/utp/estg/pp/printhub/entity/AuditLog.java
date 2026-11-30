package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Registo de auditoria de uma ação administrativa ou crítica. */
@Entity
@Table(name = "auditoria")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilizador_id")
    private Integer userId;

    @Column(name = "utilizador_email", length = 150)
    private String userEmail;

    @Column(name = "acao", nullable = false, length = 150)
    private String action;

    @Column(name = "entidade", nullable = false, length = 50)
    private String entity;

    @Column(name = "entidade_id", length = 50)
    private String entityId;

    @Column(name = "detalhes", length = 500)
    private String details;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime createdAt;

    protected AuditLog() {
    }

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

    public Long getId() { return id; }
    public Integer getUserId() { return userId; }
    public String getUserEmail() { return userEmail; }
    public String getAction() { return action; }
    public String getEntity() { return entity; }
    public String getEntityId() { return entityId; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}