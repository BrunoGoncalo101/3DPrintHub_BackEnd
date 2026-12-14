
package pt.utp.estg.pp.printhub.dto;

/**
 * Dados de uma cor de filamento, usados na gestão de cores.
 *
 * @param id         identificador da cor
 * @param name       nome da cor
 * @param hexCode    código hexadecimal no formato {@code #RRGGBB}
 * @param available  indica se a cor está disponível
 * @param materialId identificador do material a que a cor pertence
 */
public record ColorDTO(
        Integer id,
        String name,
        String hexCode,
        Boolean available,
        Integer materialId
) {
}
