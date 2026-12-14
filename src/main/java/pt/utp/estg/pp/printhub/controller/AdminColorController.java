
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.utp.estg.pp.printhub.dto.ColorDTO;
import pt.utp.estg.pp.printhub.service.ColorService;
import pt.utp.estg.pp.printhub.service.StockService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Controlador REST de gestão de cores e do stock de filamento, sob o caminho {@code /admin/colors}.
 * <p>Reservado a administradores. O stock é medido em gramas e é guardado por cor.</p>
 */
@RestController
@RequestMapping("/admin/colors")
@Tag(name = "Admin - Cores e Stock", description = "Gestão de cores e controlo de stock de filamento (só administradores)")
public class AdminColorController {

    private final ColorService colorService;
    private final StockService stockService;

    public AdminColorController(
            ColorService colorService,
            StockService stockService) {

        this.colorService = colorService;
        this.stockService = stockService;
    }

    // Criar cor
    /**
     * Cria uma nova cor associada a um material.
     *
     * @param dto dados da cor (nome, código hexadecimal no formato {@code #RRGGBB} e material)
     * @return {@code 201} com a cor criada; {@code 404} se o material não existir;
     *         {@code 400} se os dados forem inválidos, o material estiver inativo ou a cor já existir nesse material
     */
    @PostMapping
    @Operation(summary = "Criar cor", description = "Regista uma nova cor associada a um material com código hexadecimal e stock inicial.")
    public ResponseEntity<ColorDTO> createColor(
            @RequestBody ColorDTO dto) {

        try {
            ColorDTO created = colorService.createColor(dto);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(created);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Editar cor
    /**
     * Atualiza uma cor existente.
     *
     * @param id  identificador da cor
     * @param dto novos dados da cor
     * @return {@code 200} com a cor atualizada; {@code 404} se a cor ou o material não existirem;
     *         {@code 400} se os dados forem inválidos ou o nome já existir noutra cor do mesmo material
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cor", description = "Edita o nome, código hexadecimal ou material de uma cor existente.")
    public ResponseEntity<ColorDTO> updateColor(
            @PathVariable Integer id,
            @RequestBody ColorDTO dto) {

        try {
            ColorDTO updated = colorService.updateColor(id, dto);

            return ResponseEntity.ok(updated);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Tornar cor indisponível
    /**
     * Torna uma cor indisponível, sem a apagar da base de dados.
     *
     * @param id identificador da cor
     * @return {@code 204} se a cor foi desativada, ou {@code 404} se não existir
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar cor", description = "Remove ou desativa uma cor do catálogo.")
    public ResponseEntity<Void> deleteColor(
            @PathVariable Integer id) {

        try {
            colorService.deleteColor(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Consultar stock disponível de uma cor
    /**
     * Consulta o stock disponível de uma cor, em gramas.
     *
     * @param id         identificador da cor
     * @param materialId identificador do material a que a cor deve pertencer
     * @return {@code 200} com {@code colorId}, {@code materialId} e {@code stockGrams}; {@code 404} se a cor
     *         não existir; {@code 400} com a mensagem de erro se a cor não pertencer ao material ou estiver indisponível
     */
    @GetMapping("/{id}/stock")
    @Operation(summary = "Consultar stock da cor", description = "Devolve a quantidade de filamento disponível em gramas para a cor indicada.")
    public ResponseEntity<?> getStock(
            @PathVariable Integer id,
            @RequestParam Integer materialId) {

        try {
            BigDecimal stock = stockService.getAvailableStock(
                    materialId,
                    id
            );

            return ResponseEntity.ok(
                    Map.of(
                            "colorId", id,
                            "materialId", materialId,
                            "stockGrams", stock
                    )
            );

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Adicionar stock a uma cor
    /**
     * Adiciona stock a uma cor.
     * <p>O corpo do pedido deve conter a chave {@code grams} com a quantidade a somar, em gramas.</p>
     *
     * @param id         identificador da cor
     * @param materialId identificador do material a que a cor deve pertencer
     * @param body       corpo do pedido com a chave {@code grams}
     * @return {@code 200} com {@code colorId}, {@code materialId} e o novo {@code stockGrams}; {@code 404} se a cor
     *         não existir; {@code 400} com a mensagem de erro se a quantidade for inválida ou exceder os limites
     */
    @PatchMapping("/{id}/stock")
    @Operation(summary = "Atualizar stock da cor", description = "Ajusta ou repõe a quantidade de filamento disponível em gramas para a cor indicada.")
    public ResponseEntity<?> addStock(
            @PathVariable Integer id,
            @RequestParam Integer materialId,
            @RequestBody Map<String, BigDecimal> body) {

        try {
            BigDecimal gramsToAdd = body.get("grams");

            BigDecimal newStock = stockService.addStock(
                    materialId,
                    id,
                    gramsToAdd
            );

            return ResponseEntity.ok(
                    Map.of(
                            "colorId", id,
                            "materialId", materialId,
                            "stockGrams", newStock
                    )
            );

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
