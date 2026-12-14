
package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.Material;

/**
 * Repositório JPA de {@link pt.utp.estg.pp.printhub.entity.Material}.
 */
public interface MaterialRepository extends JpaRepository<Material, Integer> {

    /**
     * Indica se existe um material com o nome dado, ignorando maiúsculas e minúsculas.
     *
     * @param name nome a procurar
     * @return {@code true} se já existir
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Indica se existe outro material com o nome dado, ignorando maiúsculas e minúsculas.
     *
     * @param name nome a procurar
     * @param id   identificador do material a excluir da pesquisa
     * @return {@code true} se existir outro material com esse nome
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Integer id);
}
