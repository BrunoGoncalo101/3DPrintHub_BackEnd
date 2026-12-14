
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.utp.estg.pp.printhub.dto.ProductDTO;
import pt.utp.estg.pp.printhub.repository.ProductRepository;
import pt.utp.estg.pp.printhub.service.ProductService;

import java.math.BigDecimal;

/**
 * Controlador REST público do catálogo de produtos.
 * <p>Expõe a listagem paginada com filtros e a consulta de um produto por identificador,
 * sob o caminho {@code /products}. Só são devolvidos produtos ativos.</p>
 */
@RestController
@RequestMapping("/products")
@Tag(name = "Catálogo - Produtos", description = "Consulta pública de produtos impressos em 3D")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductService productService;

    public ProductController(
            ProductRepository productRepository,
            ProductService productService) {

        this.productRepository = productRepository;
        this.productService = productService;
    }

    // Listar e pesquisar produtos com filtros e paginação
    /**
     * Lista os produtos ativos com filtros opcionais e paginação.
     * <p>Todos os filtros são opcionais e combinam-se entre si. A pesquisa por texto procura no nome e na descrição.</p>
     *
     * @param texto       texto a procurar no nome ou na descrição do produto
     * @param categoriaId identificador da categoria
     * @param materialId  identificador do material (produtos que tenham cores desse material)
     * @param corId       identificador da cor
     * @param precoMin    preço base mínimo (inclusive)
     * @param precoMax    preço base máximo (inclusive)
     * @param page        número da página, a começar em 0 (por defeito 0)
     * @param size        tamanho da página, entre 1 e 100 (por defeito 10)
     * @return {@code 200} com a página de produtos; {@code 400} se a página for negativa, o tamanho
     *         estiver fora de 1 a 100, algum preço for negativo ou o preço mínimo for superior ao máximo
     */
    @GetMapping
    @Operation(summary = "Listar produtos", description = "Devolve o catálogo paginado de produtos ativos, com suporte a filtros e pesquisa.")
    public ResponseEntity<Page<ProductDTO>> listProducts(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) Integer materialId,
            @RequestParam(required = false) Integer corId,
            @RequestParam(required = false) BigDecimal precoMin,
            @RequestParam(required = false) BigDecimal precoMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100) {
            return ResponseEntity.badRequest().build();
        }

        if ((precoMin != null && precoMin.signum() < 0)
                || (precoMax != null && precoMax.signum() < 0)
                || (precoMin != null && precoMax != null
                && precoMin.compareTo(precoMax) > 0)) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<ProductDTO> products = productService.searchProducts(
                texto,
                categoriaId,
                materialId,
                corId,
                precoMin,
                precoMax,
                pageable
        );

        return ResponseEntity.ok(products);
    }


    // Consultar um produto pelo ID
    /**
     * Devolve um produto pelo seu identificador.
     *
     * @param id identificador do produto
     * @return {@code 200} com o produto, ou {@code 404} se não existir
     */
    @GetMapping("/{id}")
    @Operation(summary = "Consultar produto", description = "Devolve os detalhes completos de um produto específico pelo seu ID.")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Integer id) {

        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(product);

        } catch (java.util.NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
