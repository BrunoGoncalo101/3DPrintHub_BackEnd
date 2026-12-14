
package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.utp.estg.pp.printhub.dto.MaterialDTO;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.service.MaterialService;

import java.util.List;

/**
 * Controlador REST público dos materiais de impressão, sob o caminho {@code /materials}.
 */
@RestController
@RequestMapping("/materials")
@Tag(name = "Catálogo - Materiais", description = "Consulta pública de materiais disponíveis (PLA, PETG, ABS, etc.)")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /**
     * Lista os materiais de impressão, cada um com as respetivas cores disponíveis.
     *
     * @return lista de materiais
     */
    @GetMapping
    @Operation(summary = "Listar materiais", description = "Devolve os materiais de impressão disponíveis, respetivos preços por grama e cores associadas.")
    public List<MaterialDTO> listMaterials() {
        return materialService.listAllMaterials();
    }
}
