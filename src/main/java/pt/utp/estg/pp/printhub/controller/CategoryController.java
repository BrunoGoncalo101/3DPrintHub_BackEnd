
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.utp.estg.pp.printhub.dto.CategoryDTO;
import pt.utp.estg.pp.printhub.service.CategoryService;

import java.util.List;

/**
 * Controlador REST público das categorias de produtos, sob o caminho {@code /categories}.
 */
@RestController
@RequestMapping("/categories")
@Tag(name = "Catálogo - Categorias", description = "Consulta pública de categorias de produtos")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Lista as categorias existentes.
     *
     * @return lista de categorias
     */
    @GetMapping
    @Operation(summary = "Listar categorias", description = "Devolve todas as categorias ativas do catálogo.")
    public List<CategoryDTO> listCategories() {
        return categoryService.listCategories();
    }
}
