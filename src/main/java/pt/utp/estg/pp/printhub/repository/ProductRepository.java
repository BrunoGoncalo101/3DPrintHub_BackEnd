
package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pt.utp.estg.pp.printhub.entity.Product;

/**
 * Repositório JPA de {@link pt.utp.estg.pp.printhub.entity.Product}.
 * <p>Suporta pesquisas dinâmicas com {@code Specification}, usadas na listagem com filtros.</p>
 */
public interface ProductRepository extends
        JpaRepository<Product, Integer>,
        JpaSpecificationExecutor<Product> {
}
