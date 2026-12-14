
package pt.utp.estg.pp.printhub.dto;

/**
 * Dados de uma categoria de produtos.
 *
 * @param id     identificador da categoria
 * @param name   nome da categoria
 * @param active indica se a categoria está ativa
 */
public record CategoryDTO(
        Integer id,
        String name,
        Boolean active
) {
}
