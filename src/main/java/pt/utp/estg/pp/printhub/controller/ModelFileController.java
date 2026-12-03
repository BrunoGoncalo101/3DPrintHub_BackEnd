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

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/files")
@Tag(name = "Ficheiros 3D e Orçamentos", description = "Upload de modelos 3D (.stl, .3mf, .obj) e cálculo de orçamento")
public class ModelFileController {

    private final ModelFileService service;

    public ModelFileController(ModelFileService service) {
        this.service = service;
    }

    /**
     * Upload de um ficheiro 3D (.stl, .3mf, .obj, máx. 50 MB).
     * Pedido multipart/form-data com os campos: file, userId.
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
     * Calcula o orçamento estimado para a impressão 3D de um ficheiro específico.
     * Recebe parâmetros opcionais de material e percentagem de preenchimento (infill).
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