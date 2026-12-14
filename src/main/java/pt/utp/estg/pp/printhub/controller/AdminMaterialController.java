
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.MaterialDTO;
import pt.utp.estg.pp.printhub.service.MaterialService;

import java.util.NoSuchElementException;

/**
 * Controlador REST de gestão de materiais de impressão, sob o caminho {@code /admin/materials}.
 * <p>Reservado a administradores.</p>
 */
@RestController
@RequestMapping("/admin/materials")
@Tag(name = "Admin - Materiais", description = "Gestão de materiais de impressão (só administradores)")
public class AdminMaterialController {

    private final MaterialService materialService;

    public AdminMaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    // Criar material
    /**
     * Cria um novo material.
     *
     * @param dto dados do material (nome, preço por grama e densidade são obrigatórios)
     * @return {@code 201} com o material criado, ou {@code 400} se os dados forem inválidos ou o nome já existir
     */
    @PostMapping
    @Operation(summary = "Criar material", description = "Adiciona um novo material de impressão com densidade e preço por grama.")
    public ResponseEntity<MaterialDTO> createMaterial(
            @RequestBody MaterialDTO dto) {

        try {
            MaterialDTO created = materialService.createMaterial(dto);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(created);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Editar material
    /**
     * Atualiza um material existente.
     *
     * @param id  identificador do material
     * @param dto novos dados do material
     * @return {@code 200} com o material atualizado; {@code 404} se não existir;
     *         {@code 400} se os dados forem inválidos ou o nome já existir noutro material
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar material", description = "Altera os dados técnicos ou o preço por grama de um material existente.")
    public ResponseEntity<MaterialDTO> updateMaterial(
            @PathVariable Integer id,
            @RequestBody MaterialDTO dto) {

        try {
            MaterialDTO updated = materialService.updateMaterial(id, dto);

            return ResponseEntity.ok(updated);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Desativar material
    /**
     * Desativa um material, sem o apagar da base de dados.
     *
     * @param id identificador do material
     * @return {@code 204} se o material foi desativado, ou {@code 404} se não existir
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar material", description = "Remove ou desativa um material do catálogo público.")
    public ResponseEntity<Void> deleteMaterial(
            @PathVariable Integer id) {

        try {
            materialService.deleteMaterial(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
