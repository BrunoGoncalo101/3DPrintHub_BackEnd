package pt.utp.estg.pp.printhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.utp.estg.pp.printhub.entity.CartItem;

import java.util.List;
import java.util.Optional;

/** Repositório JPA dos itens do carrinho de compras ({@link CartItem}). */
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    /**
     * Devolve todos os itens do carrinho de um cliente.
     *
     * @param userId identificador do cliente
     * @return lista de itens (vazia se o carrinho estiver vazio)
     */
    List<CartItem> findByUserId(Integer userId);

    /**
     * Procura no carrinho do cliente um item com o mesmo produto, material e cor.
     * Usado para somar a quantidade em vez de criar um item repetido.
     *
     * @param userId     identificador do cliente
     * @param productId  identificador do produto
     * @param materialId identificador do material
     * @param colorId    identificador da cor
     * @return o item, se já existir
     */
    Optional<CartItem> findByUserIdAndProductIdAndMaterialIdAndColorId(
            Integer userId, Integer productId, Integer materialId, Integer colorId);

    /**
     * Procura um item pelo identificador, mas só se pertencer ao cliente indicado.
     * Impede que um cliente altere ou remova itens do carrinho de outro.
     *
     * @param id     identificador do item
     * @param userId identificador do cliente
     * @return o item, se existir e pertencer ao cliente
     */
    Optional<CartItem> findByIdAndUserId(Integer id, Integer userId);
}