
package pt.utp.estg.pp.printhub.service;

import org.springframework.stereotype.Service;
import pt.utp.estg.pp.printhub.dto.ProductDTO;
import pt.utp.estg.pp.printhub.entity.Category;
import pt.utp.estg.pp.printhub.entity.Product;
import pt.utp.estg.pp.printhub.repository.CategoryRepository;
import pt.utp.estg.pp.printhub.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.utp.estg.pp.printhub.specification.ProductSpecification;

/**
 * Serviço com a lógica de negócio dos produtos do catálogo.
 * <p>Trata a pesquisa com filtros e paginação, a criação, a edição e a desativação de produtos.
 * Os produtos nunca são apagados.</p>
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Pesquisar produtos com filtros e paginação
    /**
     * Pesquisa produtos ativos com filtros opcionais e paginação.
     *
     * @param texto       texto a procurar no nome ou na descrição
     * @param categoriaId identificador da categoria
     * @param materialId  identificador do material das cores do produto
     * @param corId       identificador da cor
     * @param precoMin    preço base mínimo (inclusive)
     * @param precoMax    preço base máximo (inclusive)
     * @param pageable    paginação e ordenação
     * @return página de produtos que cumprem os filtros
     */
    public Page<ProductDTO> searchProducts(
            String texto,
            Integer categoriaId,
            Integer materialId,
            Integer corId,
            BigDecimal precoMin,
            BigDecimal precoMax,
            Pageable pageable) {

        Page<Product> products = productRepository.findAll(
                ProductSpecification.withFilters(
                        texto,
                        categoriaId,
                        materialId,
                        corId,
                        precoMin,
                        precoMax
                ),
                pageable
        );

        return products.map(this::toDTO);
    }
    // ver o produto pelo ID
    /**
     * Devolve um produto pelo seu identificador.
     *
     * @param id identificador do produto
     * @return o produto encontrado
     * @throws java.util.NoSuchElementException se o produto não existir
     */
    public ProductDTO getProductById(Integer id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produto não encontrado."
                ));

        return toDTO(product);
    }

    // Criar produto
    /**
     * Cria um produto ativo.
     * <p>Se não vierem indicados, o material fica {@code PLA}, a avaliação {@code 4.80},
     * o número de avaliações {@code 12} e a altura de camada {@code 0.20}.</p>
     *
     * @param dto dados do produto
     * @return o produto criado
     * @throws java.util.NoSuchElementException se a categoria não existir
     * @throws IllegalArgumentException se os dados forem inválidos ou a categoria estiver inativa
     */
    public ProductDTO createProduct(ProductDTO dto) {

        validateProduct(dto);

        Category category = findActiveCategory(dto.categoryId());

        Product product = new Product();

        product.setName(dto.name().trim());
        product.setDescription(dto.description());
        product.setBasePrice(dto.basePrice());
        product.setImageUrl(dto.imageUrl());
        product.setDimensions(dto.dimensions());
        product.setActive(true);
        product.setCategory(category);
        product.setMaterial(dto.material() != null && !dto.material().isBlank() ? dto.material().trim() : "PLA");
        product.setRating(dto.rating() != null ? dto.rating() : new BigDecimal("4.80"));
        product.setRatingCount(dto.ratingCount() != null ? dto.ratingCount() : 12);
        product.setLayerHeight(dto.layerHeight() != null ? dto.layerHeight() : new BigDecimal("0.20"));
        product.setOldPrice(dto.oldPrice());

        Product savedProduct = productRepository.save(product);

        return toDTO(savedProduct);
    }

    // Editar produto
    /**
     * Atualiza um produto.
     * <p>O nome, a descrição, o preço, a imagem, as dimensões, a categoria e o preço antigo são sempre atualizados.
     * Os restantes campos só mudam quando vêm preenchidos.</p>
     *
     * @param id  identificador do produto
     * @param dto novos dados do produto
     * @return o produto atualizado
     * @throws java.util.NoSuchElementException se o produto ou a categoria não existirem
     * @throws IllegalArgumentException se os dados forem inválidos ou a categoria estiver inativa
     */
    public ProductDTO updateProduct(Integer id, ProductDTO dto) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produto não encontrado."
                ));

        validateProduct(dto);

        Category category = findActiveCategory(dto.categoryId());

        product.setName(dto.name().trim());
        product.setDescription(dto.description());
        product.setBasePrice(dto.basePrice());
        product.setImageUrl(dto.imageUrl());
        product.setDimensions(dto.dimensions());
        product.setCategory(category);
        if (dto.material() != null && !dto.material().isBlank()) product.setMaterial(dto.material().trim());
        if (dto.rating() != null) product.setRating(dto.rating());
        if (dto.ratingCount() != null) product.setRatingCount(dto.ratingCount());
        if (dto.layerHeight() != null) product.setLayerHeight(dto.layerHeight());
        product.setOldPrice(dto.oldPrice());

        if (dto.active() != null) {
            product.setActive(dto.active());
        }

        Product updatedProduct = productRepository.save(product);

        return toDTO(updatedProduct);
    }

    // Desativar produto
    /**
     * Desativa um produto.
     *
     * @param id identificador do produto
     * @throws java.util.NoSuchElementException se o produto não existir
     */
    public void deleteProduct(Integer id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produto não encontrado."
                ));

        product.setActive(false);

        productRepository.save(product);
    }

    // Validar os dados recebidos
    /**
     * Valida os dados de um produto.
     * <p>O nome é obrigatório (máximo 150 caracteres), a descrição tem no máximo 500 caracteres,
     * o preço tem de ser superior a zero e respeitar {@code DECIMAL(10,2)}, e a categoria é obrigatória.</p>
     *
     * @param dto dados a validar
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    private void validateProduct(ProductDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados do produto são obrigatórios."
            );
        }

        if (dto.name() == null || dto.name().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do produto é obrigatório."
            );
        }

        if (dto.name().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "O nome não pode ultrapassar 150 caracteres."
            );
        }

        if (dto.description() != null
                && dto.description().length() > 500) {
            throw new IllegalArgumentException(
                    "A descrição não pode ultrapassar 500 caracteres."
            );
        }

        if (dto.basePrice() == null
                || dto.basePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O preço deve ser superior a zero."
            );
        }

        if (dto.basePrice().scale() > 2
                || dto.basePrice().precision()
                - dto.basePrice().scale() > 8) {
            throw new IllegalArgumentException(
                    "O preço deve respeitar o formato DECIMAL(10,2)."
            );
        }

        if (dto.categoryId() == null) {
            throw new IllegalArgumentException(
                    "A categoria é obrigatória."
            );
        }
    }

    // Procurar categoria válida
    /**
     * Procura uma categoria e confirma que está ativa.
     *
     * @param categoryId identificador da categoria
     * @return a categoria encontrada
     * @throws java.util.NoSuchElementException se a categoria não existir
     * @throws IllegalArgumentException se a categoria estiver inativa
     */
    private Category findActiveCategory(Integer categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria não encontrada."
                ));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new IllegalArgumentException(
                    "Não é possível associar uma categoria inativa."
            );
        }

        return category;
    }

    // Converter entidade para DTO
    /**
     * Converte um {@link Product} em {@link ProductDTO}.
     *
     * @param product entidade a converter
     * @return o DTO correspondente
     */
    private ProductDTO toDTO(Product product) {

        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getBasePrice(),
                product.getImageUrl(),
                product.getDimensions(),
                product.getActive(),
                product.getCategory().getId(),
                product.getMaterial(),
                product.getRating(),
                product.getRatingCount(),
                product.getLayerHeight(),
                product.getOldPrice()
        );
    }
}
