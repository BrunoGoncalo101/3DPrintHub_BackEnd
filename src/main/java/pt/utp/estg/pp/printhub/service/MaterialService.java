
package pt.utp.estg.pp.printhub.service;

import org.springframework.stereotype.Service;
import pt.utp.estg.pp.printhub.dto.ColorOptionDTO;
import pt.utp.estg.pp.printhub.dto.MaterialDTO;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.repository.ColorRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Serviço com a lógica de negócio dos materiais de impressão.
 * <p>Valida os dados recebidos, impede nomes repetidos e desativa em vez de apagar.
 * Cada material devolvido traz as cores que estão disponíveis.</p>
 */
@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final ColorRepository colorRepository;

    public MaterialService(MaterialRepository materialRepository, ColorRepository colorRepository) {
        this.materialRepository = materialRepository;
        this.colorRepository = colorRepository;
    }

    //Listar todos os materiais
    /**
     * Lista todos os materiais, cada um com as respetivas cores disponíveis.
     *
     * @return lista de materiais
     */
    public java.util.List<MaterialDTO> listAllMaterials() {
        return materialRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    // Criar material
    /**
     * Cria um material ativo.
     *
     * @param dto dados do material
     * @return o material criado
     * @throws IllegalArgumentException se os dados forem inválidos ou já existir um material com o mesmo nome
     */
    public MaterialDTO createMaterial(MaterialDTO dto) {

        validateMaterial(dto);

        String name = dto.name().trim();

        if (materialRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "Já existe um material com este nome."
            );
        }

        Material material = new Material();

        material.setName(name);
        material.setPricePerGram(dto.pricePerGram());
        material.setDensity(dto.density());
        material.setActive(true);
        material.setDescription(dto.description());
        material.setPrintTemperature(dto.printTemperature());
        material.setStrength(dto.strength());
        material.setRecommendedFor(dto.recommendedFor());

        Material saved = materialRepository.save(material);

        return toDTO(saved);
    }

    // Editar material
    /**
     * Atualiza um material.
     * <p>O nome, o preço por grama e a densidade são sempre atualizados. Os restantes campos
     * só são alterados quando vêm preenchidos.</p>
     *
     * @param id  identificador do material
     * @param dto novos dados do material
     * @return o material atualizado
     * @throws java.util.NoSuchElementException se o material não existir
     * @throws IllegalArgumentException se os dados forem inválidos ou o nome já pertencer a outro material
     */
    public MaterialDTO updateMaterial(Integer id, MaterialDTO dto) {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Material não encontrado."
                ));

        validateMaterial(dto);

        String name = dto.name().trim();

        if (materialRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new IllegalArgumentException(
                    "Já existe outro material com este nome."
            );
        }

        material.setName(name);
        material.setPricePerGram(dto.pricePerGram());
        material.setDensity(dto.density());

        if (dto.active() != null) {
            material.setActive(dto.active());
        }
        if (dto.description() != null) {
            material.setDescription(dto.description());
        }
        if (dto.printTemperature() != null) {
            material.setPrintTemperature(dto.printTemperature());
        }
        if (dto.strength() != null) {
            material.setStrength(dto.strength());
        }
        if (dto.recommendedFor() != null) {
            material.setRecommendedFor(dto.recommendedFor());
        }

        Material updated = materialRepository.save(material);

        return toDTO(updated);
    }

    // Desativar material
    /**
     * Desativa um material.
     *
     * @param id identificador do material
     * @throws java.util.NoSuchElementException se o material não existir
     */
    public void deleteMaterial(Integer id) {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Material não encontrado."
                ));

        material.setActive(false);

        materialRepository.save(material);
    }

    // Validar os dados
    /**
     * Valida os dados de um material.
     * <p>O nome é obrigatório (máximo 100 caracteres), o preço por grama e a densidade têm de ser superiores a zero
     * e respeitar {@code DECIMAL(10,4)} e {@code DECIMAL(10,3)}, respetivamente.</p>
     *
     * @param dto dados a validar
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    private void validateMaterial(MaterialDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados do material são obrigatórios."
            );
        }

        if (dto.name() == null || dto.name().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do material é obrigatório."
            );
        }

        if (dto.name().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "O nome não pode ultrapassar 100 caracteres."
            );
        }

        if (dto.pricePerGram() == null
                || dto.pricePerGram().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O preço por grama deve ser superior a zero."
            );
        }

        if (dto.pricePerGram().scale() > 4
                || dto.pricePerGram().precision()
                - dto.pricePerGram().scale() > 6) {
            throw new IllegalArgumentException(
                    "O preço por grama deve respeitar DECIMAL(10,4)."
            );
        }

        if (dto.density() == null
                || dto.density().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "A densidade deve ser superior a zero."
            );
        }

        if (dto.density().scale() > 3
                || dto.density().precision()
                - dto.density().scale() > 7) {
            throw new IllegalArgumentException(
                    "A densidade deve respeitar DECIMAL(10,3)."
            );
        }
    }

    // Converter entidade para DTO
    /**
     * Converte um {@link Material} em {@link MaterialDTO}, incluindo as cores disponíveis.
     *
     * @param material entidade a converter
     * @return o DTO correspondente
     */
    private MaterialDTO toDTO(Material material) {
        List<ColorOptionDTO> availableColors = colorRepository
                .findByMaterialIdAndAvailableTrue(material.getId())
                .stream()
                .map(c -> new ColorOptionDTO(
                        c.getId(),
                        c.getName(),
                        c.getHexCode(),
                        material.getId()
                ))
                .toList();


        return new MaterialDTO(
                material.getId(),
                material.getName(),
                material.getPricePerGram(),
                material.getDensity(),
                material.getActive(),
                material.getDescription(),
                material.getPrintTemperature(),
                material.getStrength(),
                material.getRecommendedFor(),
                availableColors
        );
    }
}
