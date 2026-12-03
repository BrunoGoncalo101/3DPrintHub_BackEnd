
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.CategoryDTO;
import pt.utp.estg.pp.printhub.service.CategoryService;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/admin/categories")
@Tag(name = "Admin - Categorias", description = "Gestão de categorias do catálogo (só administradores)")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @Operation(summary = "Criar categoria", description = "Adiciona uma nova categoria ao catálogo.")
    public ResponseEntity<CategoryDTO> createCategory(
            @RequestBody CategoryDTO categoryDTO) {

        try {
            // Envia o nome da categoria para o Service
            CategoryDTO savedCategory =
                    categoryService.createCategory(categoryDTO.name());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedCategory);

        } catch (IllegalArgumentException e) {

            // Devolve quando o nome é inválido
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar categoria", description = "Remove ou desativa uma categoria do catálogo.")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Integer id) {

        try {
            categoryService.deleteCategory(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }


    @PutMapping("/{id}")
    @Operation(summary = "Atualizar categoria", description = "Altera o nome ou descrição de uma categoria existente.")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Integer id,
            @RequestBody CategoryDTO dto) {

        try {
            CategoryDTO updated = categoryService.updateCategory(id, dto);

            return ResponseEntity.ok(updated);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }


}
