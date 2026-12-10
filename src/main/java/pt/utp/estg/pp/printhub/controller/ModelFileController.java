package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.ModelFileResponse;
import pt.utp.estg.pp.printhub.dto.QuoteResponse;
import pt.utp.estg.pp.printhub.entity.ModelFile;
import pt.utp.estg.pp.printhub.exception.InvalidFileException;
import pt.utp.estg.pp.printhub.service.ModelFileService;

/**
 * Controlador REST responsável pela gestão de ficheiros 3D (.stl, .3mf, .obj)
 * e pelo cálculo dinâmico de orçamentos de impressão personalizada.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/files")
@Tag(name = "Ficheiros 3D e Orçamentos", description = "Upload de modelos 3D (.stl, .3mf, .obj) e cálculo de orçamento")
public class ModelFileController {

    private final ModelFileService service;

    /**
     * Construtor com injeção de dependências do serviço de ficheiros 3D.
     *
     * @param service serviço responsável pelo armazenamento e cálculo de orçamentos
     */
    public ModelFileController(ModelFileService service) {
        this.service = service;
    }

    /**
     * Efetua o upload de um modelo 3D (.stl, .3mf ou .obj até 50 MB) e regista os seus metadados.
     *
     * @param jwt    token JWT do utilizador autenticado (opcional caso seja enviado {@code userId})
     * @param file   ficheiro 3D submetido via {@code multipart/form-data}
     * @param userId identificador alternativo do utilizador quando não é utilizado token JWT
     * @return resposta HTTP 201 (Created) com os metadados do ficheiro guardado
     * @throws InvalidFileException caso o ficheiro seja vazio, exceda 50 MB ou tenha formato inválido
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Carregar ficheiro 3D", description = "Faz upload de um modelo 3D (.stl, .3mf ou .obj até 50 MB) e regista os metadados do ficheiro.")
    public ResponseEntity<ModelFileResponse> upload(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", required = false) Integer userId) throws InvalidFileException {

        Integer resolvedUserId = resolveUserId(jwt, userId);
        ModelFile saved = service.save(file, resolvedUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ModelFileResponse.from(saved));
    }

    /**
     * Calcula o orçamento estimado para a impressão 3D de um ficheiro carregado,
     * validando opcionalmente a disponibilidade de stock para a cor e quantidade indicadas.
     *
     * @param id            identificador do ficheiro 3D na base de dados
     * @param materialId    identificador do material pretendido (predefinição: 1)
     * @param infillPercent percentagem de preenchimento interno entre 10% e 100% (predefinição: 20)
     * @param colorId       identificador opcional da cor para verificação preventiva de stock
     * @param quantity      quantidade de peças a produzir (predefinição: 1)
     * @return resposta HTTP 200 (OK) com o peso estimado e o preço calculado
     * @throws InvalidFileException caso o ficheiro não exista ou não suporte cálculo automático de volume
     */
    @GetMapping("/{id}/budget")
    @Operation(summary = "Calcular orçamento STL", description = "Calcula o peso estimado, tempo e preço de impressão para o ficheiro carregado conforme material, infill e cor.")
    public ResponseEntity<QuoteResponse> getQuote(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "1") Integer materialId,
            @RequestParam(defaultValue = "20") int infillPercent,
            @RequestParam(required = false) Integer colorId,
            @RequestParam(defaultValue = "1") Integer quantity)
            throws InvalidFileException {

        QuoteResponse quote = service.calculateQuote(
                id,
                materialId,
                infillPercent
        );

        if (colorId != null) {
            service.validateQuoteStock(
                    materialId,
                    colorId,
                    quote.estimatedWeightGrams(),
                    quantity
            );
        }

        return ResponseEntity.ok(quote);
    }

    /**
     * Resolve o identificador do utilizador a partir do token JWT autenticado ou de um parâmetro de fallback.
     *
     * @param jwt            token JWT autenticado
     * @param fallbackUserId identificador enviado explicitamente no pedido
     * @return identificador numérico do utilizador
     * @throws ResponseStatusException com estado 401 (Unauthorized) se não existir autenticação válida
     */
    private Integer resolveUserId(Jwt jwt, Integer fallbackUserId) {
        if (jwt != null && jwt.getSubject() != null) {
            return Integer.valueOf(jwt.getSubject());
        }
        if (fallbackUserId != null) {
            return fallbackUserId;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É preciso iniciar sessão.");
    }
}