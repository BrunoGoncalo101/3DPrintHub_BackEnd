
package pt.utp.estg.pp.printhub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.repository.ColorRepository;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

/**
 * Serviço de gestão do stock de filamento, medido em gramas e guardado por cor.
 * <p>As operações que alteram o stock bloqueiam a linha da cor na base de dados durante a transação,
 * para evitar que pedidos em simultâneo descontem a mesma quantidade duas vezes.</p>
 */
@Service
public class StockService {

    private final ColorRepository colorRepository;

    public StockService(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    // Consultar stock de uma combinação material/cor
    /**
     * Consulta o stock disponível de uma combinação material/cor.
     *
     * @param materialId identificador do material
     * @param colorId    identificador da cor
     * @return stock disponível, em gramas
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a cor não pertencer ao material ou estiver indisponível
     */
    @Transactional(readOnly = true)
    public BigDecimal getAvailableStock(Integer materialId, Integer colorId) {
        Color color = findValidColor(materialId, colorId);
        return color.getStockGrams();
    }

    // Verificar se existe stock suficiente sem descontar
    /**
     * Verifica se existe stock suficiente, sem o descontar.
     *
     * @param materialId    identificador do material
     * @param colorId       identificador da cor
     * @param requiredGrams quantidade necessária, em gramas
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a quantidade for inválida, a cor não pertencer ao material,
     *         estiver indisponível ou o stock for insuficiente
     */
    @Transactional(readOnly = true)
    public void validateStock(
            Integer materialId,
            Integer colorId,
            BigDecimal requiredGrams) {

        validateQuantity(requiredGrams);

        Color color = findValidColor(materialId, colorId);

        if (color.getStockGrams().compareTo(requiredGrams) < 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Disponível: "
                            + color.getStockGrams()
                            + " g. Necessário: "
                            + requiredGrams + " g."
            );
        }
    }

    // Descontar stock com bloqueio para evitar pedidos simultâneos
    /**
     * Desconta stock de uma cor, bloqueando a respetiva linha durante a operação.
     *
     * @param materialId    identificador do material
     * @param colorId       identificador da cor
     * @param requiredGrams quantidade a descontar, em gramas
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a quantidade for inválida, a cor não pertencer ao material,
     *         estiver indisponível ou o stock for insuficiente
     */
    @Transactional
    public void deductStock(
            Integer materialId,
            Integer colorId,
            BigDecimal requiredGrams) {

        validateQuantity(requiredGrams);

        Color color = colorRepository.findByIdForUpdate(colorId)
                .orElseThrow(() ->
                        new NoSuchElementException("Cor não encontrada."));

        validateColorMaterial(color, materialId);

        if (color.getStockGrams().compareTo(requiredGrams) < 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para realizar o pedido."
            );
        }

        color.setStockGrams(
                color.getStockGrams().subtract(requiredGrams)
        );

        colorRepository.save(color);
    }


    /**
     * Repõe stock anteriormente reservado ou descontado, por exemplo quando uma encomenda é cancelada.
     *
     * @param materialId     identificador do material
     * @param colorId        identificador da cor
     * @param gramsToRestore quantidade a repor, em gramas
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a quantidade for inválida ou a cor não pertencer ao material
     */
    @Transactional
    public void restoreStock(
            Integer materialId,
            Integer colorId,
            BigDecimal gramsToRestore) {

        validateQuantity(gramsToRestore);

        // Bloquear a cor durante a reposição de stock
        Color color = colorRepository.findByIdForUpdate(colorId)
                .orElseThrow(() ->
                        new NoSuchElementException("Cor não encontrada."));

        // Confirmar que a cor pertence ao material indicado
        if (materialId == null ||
                !color.getMaterial().getId().equals(materialId)) {
            throw new IllegalArgumentException(
                    "A cor selecionada não pertence ao material indicado."
            );
        }

        // Repor o stock anteriormente reservado
        color.setStockGrams(
                color.getStockGrams().add(gramsToRestore)
        );

        colorRepository.save(color);
    }
    // Confirmar que a cor existe e pertence ao material
    /**
     * Procura uma cor e confirma que existe, pertence ao material e está disponível.
     *
     * @param materialId identificador do material
     * @param colorId    identificador da cor
     * @return a cor encontrada
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a cor não pertencer ao material ou estiver indisponível
     */
    private Color findValidColor(Integer materialId, Integer colorId) {
        Color color = colorRepository.findById(colorId)
                .orElseThrow(() ->
                        new NoSuchElementException("Cor não encontrada."));

        validateColorMaterial(color, materialId);
        return color;
    }

    /**
     * Confirma que a cor pertence ao material indicado e que ambos estão disponíveis.
     *
     * @param color      cor a validar
     * @param materialId identificador do material esperado
     * @throws IllegalArgumentException se a cor não pertencer ao material ou algum deles estiver indisponível
     */
    private void validateColorMaterial(Color color, Integer materialId) {
        if (materialId == null
                || !color.getMaterial().getId().equals(materialId)) {
            throw new IllegalArgumentException(
                    "A cor selecionada não pertence ao material indicado."
            );
        }

        if (!Boolean.TRUE.equals(color.getAvailable())
                || !Boolean.TRUE.equals(color.getMaterial().getActive())) {
            throw new IllegalArgumentException(
                    "O material ou a cor não está disponível."
            );
        }
    }

    /**
     * Confirma que a quantidade é superior a zero.
     *
     * @param requiredGrams quantidade a validar, em gramas
     * @throws IllegalArgumentException se a quantidade for nula ou não for positiva
     */
    private void validateQuantity(BigDecimal requiredGrams) {
        if (requiredGrams == null
                || requiredGrams.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade de material deve ser superior a zero."
            );
        }
    }

    /**
     * Adiciona stock a uma cor, bloqueando a respetiva linha durante a operação.
     * <p>O novo valor tem de caber em {@code DECIMAL(12,2)}.</p>
     *
     * @param materialId identificador do material
     * @param colorId    identificador da cor
     * @param gramsToAdd quantidade a adicionar, em gramas
     * @return o novo stock da cor, em gramas
     * @throws java.util.NoSuchElementException se a cor não existir
     * @throws IllegalArgumentException se a quantidade for inválida, a cor não pertencer ao material
     *         ou o novo stock ultrapassar os limites permitidos
     */
    @Transactional
    public BigDecimal addStock(
            Integer materialId,
            Integer colorId,
            BigDecimal gramsToAdd) {

        validateQuantity(gramsToAdd);

        Color color = colorRepository.findByIdForUpdate(colorId)
                .orElseThrow(() ->
                        new NoSuchElementException("Cor não encontrada."));

        if (materialId == null ||
                !color.getMaterial().getId().equals(materialId)) {
            throw new IllegalArgumentException(
                    "A cor não pertence ao material indicado."
            );
        }

        BigDecimal newStock = color.getStockGrams().add(gramsToAdd);

        if (newStock.precision() - newStock.scale() > 10 ||
                newStock.scale() > 2) {
            throw new IllegalArgumentException(
                    "Quantidade de stock fora dos limites permitidos."
            );
        }

        color.setStockGrams(newStock);

        colorRepository.save(color);

        return newStock;
    }

}
