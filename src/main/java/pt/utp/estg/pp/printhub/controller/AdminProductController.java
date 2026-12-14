
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.ProductDTO;
import pt.utp.estg.pp.printhub.service.ProductService;

import java.util.NoSuchElementException;

/**
 * Controlador REST de gestão de produtos, sob o caminho {@code /admin/products}.
 * <p>Reservado a administradores.</p>
 */
@RestController
@RequestMapping("/admin/products")
@Tag(name = "Admin - Produtos", description = "Gestão de produtos do catálogo (só administradores)")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // Criar produto
    /**
     * Cria um novo produto.
     *
     * @param dto dados do produto a criar
     * @return {@code 201} com o produto criado; {@code 404} se a categoria não existir;
     *         {@code 400} se os dados forem inválidos
     */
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
    /**
     * Atualiza um produto existente.
     *
     * @param id  identificador do produto
     * @param dto novos dados do produto
     * @return {@code 200} com o produto atualizado; {@code 404} se o produto ou a categoria não existirem;
     *         {@code 400} se os dados forem inválidos
     */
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
    /**
     * Desativa um produto. O produto não é apagado da base de dados, apenas deixa de aparecer no catálogo.
     *
     * @param id identificador do produto
     * @return {@code 204} se o produto foi desativado, ou {@code 404} se não existir
     */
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
