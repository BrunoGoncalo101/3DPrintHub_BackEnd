package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;

/**
 * Entidade JPA que representa um item do carrinho de compras de um cliente (tabela {@code carrinho_itens}).
 * <p>
 * Cada item corresponde a um produto do catálogo com o material, a cor e a quantidade escolhidos.
 * A combinação utilizador + produto + material + cor é única: se o cliente voltar a adicionar
 * o mesmo produto, a quantidade é somada em vez de ser criado um novo item.
 */
@Entity
@Table(name="carrinho_itens")
public class CartItem {

    /** Identificador único do item. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Cliente a quem pertence o carrinho. */
    @ManyToOne
    @JoinColumn(name = "utilizador_id", nullable = false)
    private User user;

    /** Produto do catálogo adicionado ao carrinho. */
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private Product product;

    /** Material escolhido para imprimir o produto. */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /** Cor escolhida (tem de pertencer ao material). */
    @ManyToOne
    @JoinColumn(name = "cor_id", nullable = false)
    private Color color;

    /** Quantidade pretendida, entre 1 e 10. */
    @Column(name = "quantidade", nullable = false)
    private Integer quantity;

    /** Construtor vazio exigido pelo JPA. */
    public CartItem() {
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

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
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
}
