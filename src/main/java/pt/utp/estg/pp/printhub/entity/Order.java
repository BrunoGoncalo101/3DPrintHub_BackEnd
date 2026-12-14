package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;
import pt.utp.estg.pp.printhub.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA que representa uma encomenda (tabela {@code encomendas}).
 * <p>
 * Uma encomenda pode pertencer a um cliente com conta ou a um convidado. No caso do convidado,
 * o utilizador fica vazio e são guardados o nome, o email e/ou o telemóvel indicados na compra.
 * O total já inclui os portes.
 */
@Entity
@Table(name="encomendas")
public class Order {
    /** Identificador único da encomenda. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Cliente que fez a encomenda; {@code null} nas encomendas de convidado. */
    @ManyToOne
    @JoinColumn(name = "utilizador_id")
    private User user;

    /** Estado atual da encomenda; começa em {@link OrderStatus#PENDING_PAYMENT}. */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;

    /** Valor total a pagar (produtos + portes). */
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    /** Portes de envio: 4,99 € abaixo de 50 € em produtos, gratuitos a partir daí. */
    @Column(name = "portes", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    /** Morada de entrega. */
    @Column(name = "morada_entrega", nullable = false)
    private String shippingAddress;

    /** Nome do convidado (só nas encomendas sem conta). */
    @Column(name = "nome_convidado", length = 100)
    private String guestName;

    /** Email de contacto do convidado (só nas encomendas sem conta). */
    @Column(name = "email_convidado", length = 150)
    private String guestEmail;

    /** Telemóvel de contacto do convidado (só nas encomendas sem conta). */
    @Column(name = "telemovel_convidado", length = 20)
    private String guestPhone;

    /** Data e hora de criação, preenchida automaticamente ao gravar. */
    @Column(name = "criada_em", nullable = false)
    private LocalDateTime createdAt;

    /** Linhas (produtos) da encomenda; são gravadas e apagadas juntamente com a encomenda. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    /** Construtor vazio exigido pelo JPA. */
    public Order() {
    }

    /** Preenche a data de criação antes de a encomenda ser gravada pela primeira vez. */
    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Adiciona uma linha à encomenda e liga a linha a esta encomenda (relação nos dois sentidos).
     *
     * @param line linha a adicionar
     */
    public void addLine(OrderLine line) {
        lines.add(line);
        line.setOrder(this);
    }

    public Integer getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }
}