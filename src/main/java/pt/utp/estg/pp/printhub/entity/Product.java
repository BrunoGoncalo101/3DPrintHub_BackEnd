package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidade JPA que representa um produto do catálogo (tabela {@code produtos}).
 * <p>Pertence a uma {@link Category}, tem um conjunto de {@link Color} disponíveis e um peso em gramas
 * que serve para reservar stock de filamento.</p>
 */
@Entity
@Table(name = "produtos")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, length = 150)
    private String name;

    @Column(name = "descricao", length = 500)
    private String description;

    @Column(name = "preco_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "imagem_url")
    private String imageUrl;

    @Column(name = "dimensoes")
    private String dimensions;

    @Column(name = "ativo", nullable = false)
    private Boolean active = true;

    @Column(name = "material", length = 50)
    private String material = "PLA";

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating = new BigDecimal("4.80");

    @Column(name = "rating_count")
    private Integer ratingCount = 12;

    @Column(name = "layer_height", precision = 4, scale = 2)
    private BigDecimal layerHeight = new BigDecimal("0.20");

    @Column(name = "old_price", precision = 10, scale = 2)
    private BigDecimal oldPrice;

    // Material gasto a imprimir uma unidade, em gramas (usado na reserva de stock)
    @Column(name = "peso_gramas", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightGrams = new BigDecimal("50.00");

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Category category;

    @ManyToMany
    @JoinTable(
            name = "produto_cores",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "cor_id")
    )
    private Set<Color> colors = new HashSet<>();

    public Product() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Integer getRatingCount() { return ratingCount; }
    public void setRatingCount(Integer ratingCount) { this.ratingCount = ratingCount; }

    public BigDecimal getLayerHeight() { return layerHeight; }
    public void setLayerHeight(BigDecimal layerHeight) { this.layerHeight = layerHeight; }

    public BigDecimal getOldPrice() { return oldPrice; }
    public void setOldPrice(BigDecimal oldPrice) { this.oldPrice = oldPrice; }

    public BigDecimal getWeightGrams() { return weightGrams; }
    public void setWeightGrams(BigDecimal weightGrams) { this.weightGrams = weightGrams; }

    //  cores disponíveis
    public Set<Color> getColors() {
        return colors;
    }

    public void setColors(Set<Color> colors) {
        this.colors = colors;
    }
}