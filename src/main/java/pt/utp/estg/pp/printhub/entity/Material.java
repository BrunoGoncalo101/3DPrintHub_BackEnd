
package pt.utp.estg.pp.printhub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidade JPA que representa um material de impressão 3D (tabela {@code materiais}),
 * com preço por grama, densidade e características técnicas.
 */
@Entity
@Table(name = "materiais")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, length = 100)
    private String name;

    @Column(name = "preco_por_grama", nullable = false, precision = 10, scale = 4)
    private BigDecimal pricePerGram;

    @Column(name = "densidade", nullable = false, precision = 10, scale = 3)
    private BigDecimal density;

    @Column(name = "ativo", nullable = false)
    private Boolean active = true;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String description;

    @Column(name = "temperatura_impressao", length = 50)
    private String printTemperature;

    @Column(name = "resistencia", length = 50)
    private String strength;

    @Column(name = "recomendado_para", length = 255)
    private String recommendedFor;

    public Material() {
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

    public BigDecimal getPricePerGram() {
        return pricePerGram;
    }

    public void setPricePerGram(BigDecimal pricePerGram) {
        this.pricePerGram = pricePerGram;
    }

    public BigDecimal getDensity() {
        return density;
    }

    public void setDensity(BigDecimal density) {
        this.density = density;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPrintTemperature() { return printTemperature; }
    public void setPrintTemperature(String printTemperature) { this.printTemperature = printTemperature; }

    public String getStrength() { return strength; }
    public void setStrength(String strength) { this.strength = strength; }

    public String getRecommendedFor() { return recommendedFor; }
    public void setRecommendedFor(String recommendedFor) { this.recommendedFor = recommendedFor; }
}
