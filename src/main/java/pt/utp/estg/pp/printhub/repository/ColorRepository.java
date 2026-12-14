
package pt.utp.estg.pp.printhub.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.utp.estg.pp.printhub.entity.Color;

import java.util.Optional;

/**
 * Repositório JPA de {@link Color}.
 */
public interface ColorRepository extends JpaRepository<Color, Integer> {

    /**
     * Indica se existe uma cor com o nome dado no material indicado, ignorando maiúsculas e minúsculas.
     *
     * @param name       nome da cor
     * @param materialId identificador do material
     * @return {@code true} se já existir
     */
    boolean existsByNameIgnoreCaseAndMaterialId(
            String name, Integer materialId);

    /**
     * Indica se existe outra cor com o nome dado no material indicado, ignorando maiúsculas e minúsculas.
     *
     * @param name       nome da cor
     * @param materialId identificador do material
     * @param id         identificador da cor a excluir da pesquisa
     * @return {@code true} se existir outra cor com esse nome nesse material
     */
    boolean existsByNameIgnoreCaseAndMaterialIdAndIdNot(
            String name, Integer materialId, Integer id);

    /**
     * Lista as cores disponíveis de um material.
     *
     * @param materialId identificador do material
     * @return cores disponíveis desse material
     */
    java.util.List<Color> findByMaterialIdAndAvailableTrue(Integer materialId);

    /**
     * Lista todas as cores disponíveis.
     *
     * @return cores disponíveis de todos os materiais
     */
    java.util.List<Color> findByAvailableTrue();

    // Bloqueia a linha da cor durante uma operação de stock
    /**
     * Procura uma cor bloqueando a linha para escrita ({@code PESSIMISTIC_WRITE}) até ao fim da transação.
     * <p>Usado nas operações de stock para impedir alterações simultâneas.</p>
     *
     * @param colorId identificador da cor
     * @return a cor, se existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Color c WHERE c.id = :colorId")
    Optional<Color> findByIdForUpdate(@Param("colorId") Integer colorId);
}
