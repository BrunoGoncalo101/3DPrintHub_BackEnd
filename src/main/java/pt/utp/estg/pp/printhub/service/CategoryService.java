
package pt.utp.estg.pp.printhub.service;

import org.springframework.stereotype.Service;
import pt.utp.estg.pp.printhub.dto.CategoryDTO;
import pt.utp.estg.pp.printhub.entity.Category;
import pt.utp.estg.pp.printhub.repository.CategoryRepository;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Serviço com a lógica de negócio das categorias de produtos.
 * <p>As categorias nunca são apagadas: a remoção limita-se a desativá-las.</p>
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Lista todas as categorias.
     *
     * @return lista de categorias, ativas e inativas
     */
    public List<CategoryDTO> listCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Cria uma categoria ativa.
     * <p>O nome é limpo de espaços nas extremidades e não pode repetir-se, ignorando maiúsculas e minúsculas.</p>
     *
     * @param name nome da categoria
     * @return a categoria criada
     * @throws IllegalArgumentException se o nome estiver vazio ou já existir uma categoria com esse nome
     */
    public CategoryDTO createCategory(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da categoria é obrigatório."
            );
        }

        String cleanName = name.trim();

        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria com este nome."
            );
        }

        Category category = new Category();
        category.setName(cleanName);
        category.setActive(true);

        Category savedCategory = categoryRepository.save(category);

        return toDTO(savedCategory);
    }


    /**
     * Atualiza o nome de uma categoria e, se vier indicado, o seu estado.
     *
     * @param id          identificador da categoria
     * @param categoryDTO novos dados da categoria
     * @return a categoria atualizada
     * @throws java.util.NoSuchElementException se a categoria não existir
     * @throws IllegalArgumentException se o nome estiver vazio ou já pertencer a outra categoria
     */
    public CategoryDTO updateCategory(Integer id, CategoryDTO categoryDTO) {


        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria não encontrada."
                ));

        // Validar o nome recebido
        if (categoryDTO == null ||
                categoryDTO.name() == null ||
                categoryDTO.name().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da categoria é obrigatório."
            );
        }

        String cleanName = categoryDTO.name().trim();

        // nao deixa ter nomes duplicados
        if (!category.getName().equalsIgnoreCase(cleanName)
                && categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria com este nome."
            );
        }

        // aatualiza os dados
        category.setName(cleanName);

        if (categoryDTO.active() != null) {
            category.setActive(categoryDTO.active());
        }

        // guarda as alterações
        Category updatedCategory = categoryRepository.save(category);

        return toDTO(updatedCategory);
    }


    /**
     * Desativa uma categoria.
     *
     * @param id identificador da categoria
     * @throws java.util.NoSuchElementException se a categoria não existir
     */
    public void deleteCategory(Integer id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria não encontrada."
                ));

        category.setActive(false);
        categoryRepository.save(category);
    }




    /**
     * Converte uma entidade {@link Category} em {@link CategoryDTO}.
     *
     * @param category entidade a converter
     * @return o DTO correspondente
     */
    private CategoryDTO toDTO(Category category) {
        return new CategoryDTO(
                category.getId(),
                category.getName(),
                category.getActive()
        );
    }
}
