package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;
import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.time.LocalDateTime;

/**
 * Entidade JPA que regista uma mudança de estado de uma encomenda (tabela {@code historico_encomendas}).
 * <p>
 * É criado um registo quando a encomenda nasce e sempre que o estado muda (pagamento ou alteração pelo administrador).
 */
@Entity
@Table(name = "historico_encomendas")
public class OrderStatusHistory {

    /** Identificador único do registo. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Encomenda a que o registo diz respeito. */
    @ManyToOne
    @JoinColumn(name = "encomenda_id", nullable = false)
    private Order order;

    /** Estado anterior; {@code null} no primeiro registo (criação da encomenda). */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 30)
    private OrderStatus previousStatus;

    /** Novo estado da encomenda. */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_novo", nullable = false, length = 30)
    private OrderStatus newStatus;

    /** Utilizador que fez a mudança; {@code null} quando foi um convidado. */
    @ManyToOne
    @JoinColumn(name = "alterado_por")
    private User changedBy;

    /** Data e hora da mudança, preenchida automaticamente ao gravar. */
    @Column(name = "alterado_em", nullable = false)
    private LocalDateTime changedAt;

    /** Construtor vazio exigido pelo JPA. */
    public OrderStatusHistory() {
    }

    /** Preenche a data da mudança antes de o registo ser gravado. */
    @PrePersist
    void onCreate() {
        this.changedAt = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OrderStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(OrderStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public OrderStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(OrderStatus newStatus) {
        this.newStatus = newStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}