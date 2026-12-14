package pt.utp.estg.pp.printhub.dto;

/**
 * Cor disponível para escolha, apresentada ao cliente.
 *
 * @param id         identificador da cor
 * @param name       nome da cor
 * @param hexCode    código hexadecimal da cor
 * @param materialId identificador do material a que a cor pertence
 */
public record ColorOptionDTO(
        Integer id,
        String name,
        String hexCode,
        Integer materialId
) {
}