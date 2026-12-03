package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.utp.estg.pp.printhub.dto.ProductionQueueItemDTO;
import pt.utp.estg.pp.printhub.service.CustomRequestService;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/admin/production")
@Tag(name = "Admin - Produção", description = "Acompanhamento da fila e estado de produção (só administradores)")
public class AdminProductionController {

    private final CustomRequestService customRequestService;

    public AdminProductionController(CustomRequestService customRequestService) {
        this.customRequestService = customRequestService;
    }

    @GetMapping
    @Operation(summary = "Consultar fila de produção", description = "Lista os trabalhos e encomendas atualmente em fila ou em curso na produção 3D.")
    public ResponseEntity<List<ProductionQueueItemDTO>> getProductionQueue() {
        return ResponseEntity.ok(customRequestService.getProductionQueue());
    }
}