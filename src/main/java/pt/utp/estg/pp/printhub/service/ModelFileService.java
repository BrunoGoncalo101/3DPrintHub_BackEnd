package pt.utp.estg.pp.printhub.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import pt.utp.estg.pp.printhub.dto.QuoteResponse;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.entity.ModelFile;
import pt.utp.estg.pp.printhub.exception.FileStorageException;
import pt.utp.estg.pp.printhub.exception.InvalidFileException;
import pt.utp.estg.pp.printhub.model.FileFormat;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.repository.ModelFileRepository;
import pt.utp.estg.pp.printhub.util.StlParser;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Serviço responsável pela validação, armazenamento físico, análise geométrica
 * de ficheiros 3D (.stl, .3mf, .obj) e cálculo dinâmico de orçamentos de impressão.
 */
@Service
public class ModelFileService {

    private static final long MAX_FILE_SIZE_BYTES = 50L * 1024 * 1024;
    private static final int MAX_FILE_NAME_LENGTH = 255;

    private final ModelFileRepository repository;
    private final Path uploadPath;
    private final MaterialRepository materialRepository;
    private final StockService stockService;

    /**
     * Construtor com injeção de dependências e configuração da diretoria de uploads.
     *
     * @param repository         repositório de metadados de ficheiros 3D
     * @param uploadPath         caminho base configurado para armazenamento físico no disco
     * @param materialRepository repositório de materiais de impressão
     * @param stockService       serviço de validação de stock de filamento
     */
    public ModelFileService(
            ModelFileRepository repository,
            @Value("${app.uploads.dir}") String uploadPath,
            MaterialRepository materialRepository,
            StockService stockService) {

        this.repository = repository;
        this.uploadPath = Path.of(uploadPath).toAbsolutePath().normalize();
        this.materialRepository = materialRepository;
        this.stockService = stockService;
    }

    /**
     * Valida o ficheiro 3D submetido, guarda-o no sistema de ficheiros local com nome único (UUID),
     * extrai automaticamente o volume e dimensões (no caso de modelos .stl) e persiste os metadados na BD.
     *
     * @param file   ficheiro 3D enviado pelo utilizador
     * @param userId identificador do utilizador proprietário do ficheiro
     * @return entidade {@link ModelFile} persistida na base de dados
     * @throws InvalidFileException caso o ficheiro seja vazio, exceda 50 MB, tenha formato inválido ou malha corrompida
     */
    public ModelFile save(MultipartFile file, Integer userId)
            throws InvalidFileException {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException(
                    "O ficheiro está vazio ou não foi enviado."
            );
        }

        if (userId == null) {
            throw new InvalidFileException(
                    "O ID do utilizador é obrigatório."
            );
        }

        String originalName = sanitizeFileName(file.getOriginalFilename());

        FileFormat format = FileFormat.fromFileName(originalName);

        if (format == null) {
            throw new InvalidFileException(
                    "Formato não suportado. Por favor use .stl, .3mf ou .obj."
            );
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new InvalidFileException(
                    "O ficheiro excede o limite máximo de 50 MB."
            );
        }

        String savedFileName = UUID.randomUUID()
                + "."
                + format.getDbValue().toLowerCase();

        Path targetPath = uploadPath.resolve(savedFileName).normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new InvalidFileException(
                    "Caminho de ficheiro inválido."
            );
        }

        saveToDisk(file, targetPath);

        ModelFile modelFile = new ModelFile();

        modelFile.setOriginalName(originalName);
        modelFile.setFilePath(savedFileName);
        modelFile.setSizeBytes((int) file.getSize());
        modelFile.setFormat(format);
        modelFile.setUserId(userId);

        if (format == FileFormat.STL) {

            try (InputStream inputStream = file.getInputStream()) {

                StlParser.StlAnalysisResult analysis =
                        StlParser.parseBinaryStl(inputStream);

                modelFile.setVolumeCm3(
                        BigDecimal.valueOf(analysis.volumeCm3())
                );

                modelFile.setDimensionX(
                        BigDecimal.valueOf(analysis.widthX())
                );

                modelFile.setDimensionY(
                        BigDecimal.valueOf(analysis.depthY())
                );

                modelFile.setDimensionZ(
                        BigDecimal.valueOf(analysis.heightZ())
                );

            } catch (Exception e) {

                deleteQuietly(targetPath);

                throw new InvalidFileException(
                        "Falha ao analisar a geometria do ficheiro STL: "
                                + e.getMessage()
                );
            }
        }

        try {
            return repository.save(modelFile);

        } catch (RuntimeException e) {

            deleteQuietly(targetPath);
            throw e;
        }
    }

    /**
     * Calcula o orçamento estimado de impressão (peso em gramas e preço total em euros)
     * com base no volume do ficheiro .stl, na densidade/preço do material e no preenchimento (infill).
     *
     * @param fileId        identificador do ficheiro 3D
     * @param materialId    identificador do material selecionado
     * @param infillPercent percentagem de preenchimento interno (entre 10 e 100)
     * @return DTO {@link QuoteResponse} com os valores calculados
     * @throws InvalidFileException     caso o ficheiro não exista ou não tenha volume calculado (ex.: .obj/.3mf)
     * @throws IllegalArgumentException caso o material seja inexistente/inativo ou o infill esteja fora do intervalo
     */
    public QuoteResponse calculateQuote(
            Integer fileId,
            Integer materialId,
            int infillPercent) throws InvalidFileException {

        ModelFile modelFile = repository.findById(fileId)
                .orElseThrow(() -> new InvalidFileException(
                        "Ficheiro não encontrado com o id: " + fileId
                ));

        if (modelFile.getVolumeCm3() == null) {
            throw new InvalidFileException(
                    "O orçamento automático por volume está atualmente "
                            + "disponível apenas para ficheiros .STL. "
                            + "Ficheiros .OBJ e .3MF requerem análise manual."
            );
        }

        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Material não encontrado."
                ));

        if (!Boolean.TRUE.equals(material.getActive())) {
            throw new IllegalArgumentException(
                    "Material indisponível."
            );
        }

        if (infillPercent < 10 || infillPercent > 100) {
            throw new IllegalArgumentException(
                    "A percentagem de preenchimento deve estar entre 10 e 100."
            );
        }

        double densityGcm3 = material.getDensity().doubleValue();
        double pricePerGram = material.getPricePerGram().doubleValue();
        String materialName = material.getName();

        double volume = modelFile.getVolumeCm3().doubleValue();
        double infillFactor = infillPercent / 100.0;

        double weightGrams = volume * densityGcm3 * infillFactor;
        double price = weightGrams * pricePerGram;

        BigDecimal estimatedWeight = BigDecimal.valueOf(weightGrams)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalPrice = BigDecimal.valueOf(price)
                .setScale(2, RoundingMode.HALF_UP);

        return new QuoteResponse(
                modelFile.getId(),
                modelFile.getOriginalName(),
                modelFile.getVolumeCm3(),
                materialId,
                materialName,
                infillPercent,
                estimatedWeight,
                totalPrice
        );
    }

    /**
     * Valida preventivamente se existe stock de filamento suficiente para produzir
     * a quantidade total de peças solicitada, sem efetuar desconto no inventário.
     *
     * @param materialId           identificador do material
     * @param colorId              identificador da cor
     * @param estimatedWeightGrams peso estimado de uma unidade em gramas
     * @param quantity             número de unidades pretendidas
     * @throws IllegalArgumentException caso a quantidade ou o peso sejam inválidos, ou o stock seja insuficiente
     */
    public void validateQuoteStock(
            Integer materialId,
            Integer colorId,
            BigDecimal estimatedWeightGrams,
            Integer quantity) {

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser superior a zero."
            );
        }

        if (estimatedWeightGrams == null ||
                estimatedWeightGrams.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O peso estimado deve ser superior a zero."
            );
        }

        BigDecimal requiredGrams = estimatedWeightGrams
                .multiply(BigDecimal.valueOf(quantity));

        stockService.validateStock(
                materialId,
                colorId,
                requiredGrams
        );
    }

    /**
     * Grava fisicamente o fluxo de bytes do ficheiro na diretoria de destino.
     *
     * @param file       ficheiro recebido via multipart
     * @param targetPath caminho absoluto normalizado no servidor
     * @throws FileStorageException caso ocorra um erro de escrita em disco
     */
    private void saveToDisk(MultipartFile file, Path targetPath) {

        try {
            Files.createDirectories(uploadPath);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath);
            }

        } catch (IOException e) {
            throw new FileStorageException(
                    "Não foi possível guardar o ficheiro no disco.",
                    e
            );
        }
    }

    /**
     * Remove silenciosamente um ficheiro do disco em caso de falha posterior durante o registo.
     *
     * @param path caminho do ficheiro a eliminar
     */
    private void deleteQuietly(Path path) {

        try {
            Files.deleteIfExists(path);

        } catch (IOException ignored) {
            // Limpeza best-effort
        }
    }

    /**
     * Sanitiza o nome original do ficheiro, removendo prefixos de diretoria e validando o comprimento máximo.
     *
     * @param fileName nome original enviado pelo cliente
     * @return nome limpo e seguro do ficheiro
     * @throws InvalidFileException caso o nome seja vazio ou exceda 255 caracteres
     */
    private static String sanitizeFileName(String fileName)
            throws InvalidFileException {

        if (fileName == null || fileName.isBlank()) {
            throw new InvalidFileException(
                    "O nome do ficheiro não pode estar vazio."
            );
        }

        String cleanPath = StringUtils.cleanPath(fileName);

        int lastSeparator = Math.max(
                cleanPath.lastIndexOf('/'),
                cleanPath.lastIndexOf('\\')
        );

        String nameOnly = (
                lastSeparator >= 0
                        ? cleanPath.substring(lastSeparator + 1)
                        : cleanPath
        ).trim();

        if (nameOnly.isEmpty()) {
            throw new InvalidFileException(
                    "O nome do ficheiro não pode estar vazio."
            );
        }

        if (nameOnly.length() > MAX_FILE_NAME_LENGTH) {
            throw new InvalidFileException(
                    "O nome do ficheiro é demasiado longo."
            );
        }

        return nameOnly;
    }
}