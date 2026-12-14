
package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.Category;

// o JPA vai dar varios metodos tipo, findALL, findbyid, save, deletebyid

/**
 * Repositório JPA de {@link pt.utp.estg.pp.printhub.entity.Category}.
 */
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    /**
     * Indica se existe uma categoria com o nome dado, ignorando maiúsculas e minúsculas.
     *
     * @param name nome a procurar
     * @return {@code true} se já existir
     */
    boolean existsByNameIgnoreCase(String name);


    /**
     * Indica se existe outra categoria com o nome dado, ignorando maiúsculas e minúsculas.
     *
     * @param name nome a procurar
     * @param id   identificador da categoria a excluir da pesquisa
     * @return {@code true} se existir outra categoria com esse nome
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Integer id);
}
