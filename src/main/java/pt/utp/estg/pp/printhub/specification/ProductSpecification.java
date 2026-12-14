package pt.utp.estg.pp.printhub.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.entity.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Critérios de pesquisa dinâmica de produtos, usados na listagem do catálogo.
 */
public class ProductSpecification {

    /**
     * Constrói a especificação de pesquisa de produtos.
     * <p>Só considera produtos ativos. Os filtros a {@code null} (ou o texto em branco) são ignorados.
     * O texto procura no nome e na descrição, sem distinguir maiúsculas de minúsculas. Filtrar por material
     * ou por cor obriga a que o produto tenha uma cor correspondente, sem devolver produtos repetidos.</p>
     *
     * @param texto       texto a procurar no nome ou na descrição
     * @param categoriaId identificador da categoria
     * @param materialId  identificador do material das cores do produto
     * @param corId       identificador da cor
     * @param precoMin    preço base mínimo (inclusive)
     * @param precoMax    preço base máximo (inclusive)
     * @return especificação a passar ao repositório
     */
    public static Specification<Product> withFilters(
            String texto,
            Integer categoriaId,
            Integer materialId,
            Integer corId,
            BigDecimal precoMin,
            BigDecimal precoMax) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("active")));

            // Pesquisa por nome
            if (texto != null && !texto.isBlank()) {
                String pesquisa = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pesquisa),
                        cb.like(cb.lower(root.get("description")), pesquisa)
                ));
            }

            if (categoriaId != null) {
                predicates.add(cb.equal(
                        root.get("category").get("id"),
                        categoriaId
                ));
            }

            if (materialId != null || corId != null) {

                Join<Product, Color> colors =
                        root.join("colors", JoinType.INNER);

                if (materialId != null) {
                    predicates.add(cb.equal(
                            colors.get("material").get("id"),
                            materialId
                    ));
                }

                if (corId != null) {
                    predicates.add(cb.equal(
                            colors.get("id"),
                            corId
                    ));
                }

                // Evita produtos duplicados
                query.distinct(true);
            }

            if (precoMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("basePrice"),
                        precoMin
                ));
            }

            if (precoMax != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("basePrice"),
                        precoMax
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
