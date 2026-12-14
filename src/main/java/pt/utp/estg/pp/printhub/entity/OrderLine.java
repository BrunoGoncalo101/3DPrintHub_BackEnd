package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Entidade JPA que representa uma linha de uma encomenda (tabela {@code linhas_encomenda}).
 * <p>
 * Guarda o preço unitário no momento da compra, para que alterações futuras ao preço do produto
 * não afetem encomendas já feitas, e as gramas de filamento reservadas no stock para esta linha.
 */
@Entity
@Table(name = "linhas_encomenda")
public class OrderLine {

    /** Identificador único da linha. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Encomenda a que a linha pertence. */
    @ManyToOne
    @JoinColumn(name = "encomenda_id", nullable = false)
    private Order order;

    /** Produto do catálogo encomendado. */
    @ManyToOne
    @JoinColumn(name = "produto_id")
    private Product product;

    /**
     * Identificador de um pedido personalizado; reservado para uso futuro (atualmente não utilizado).
     */
    @Column(name = "pedido_id")
    private Integer requestId;

    /** Material escolhido. */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /** Cor escolhida. */
    @ManyToOne
    @JoinColumn(name = "cor_id", nullable = false)
    private Color color;

    /** Quantidade encomendada. */
    @Column(name = "quantidade", nullable = false)
    private Integer quantity;

    /** Preço unitário do produto no momento da compra. */
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Gramas de filamento reservadas no stock para esta linha (0 nas encomendas anteriores à reserva de stock).
     */
    @Column(name = "gramas", nullable = false, precision = 12, scale = 2)
    private BigDecimal grams = BigDecimal.ZERO;

    /** Construtor vazio exigido pelo JPA. */
    public OrderLine() {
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

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getGrams() {
        return grams;
    }

    public void setGrams(BigDecimal grams) {
        this.grams = grams;
    }
}