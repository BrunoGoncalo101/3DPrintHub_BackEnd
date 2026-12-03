
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.ProductDTO;
import pt.utp.estg.pp.printhub.service.ProductService;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/admin/products")
@Tag(name = "Admin - Produtos", description = "Gestão de produtos do catálogo (só administradores)")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // Criar produto
    @PostMapping
    @Operation(summary = "Criar produto", description = "Adiciona um novo produto impresso em 3D ao catálogo com categoria, preço base e especificações.")
    public ResponseEntity<ProductDTO> createProduct(
            @RequestBody ProductDTO dto) {

        try {
            ProductDTO created = productService.createProduct(dto);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(created);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Editar produto
    @PutMapping("/{id}")
    @Operation(summary = "Editar produto", description = "Atualiza os dados, preço ou disponibilidade de um produto existente.")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Integer id,
            @RequestBody ProductDTO dto) {

        try {
            ProductDTO updated = productService.updateProduct(id, dto);

            return ResponseEntity.ok(updated);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Desativar produto
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar produto", description = "Remove ou desativa um produto do catálogo público.")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Integer id) {

        try {
            productService.deleteProduct(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
