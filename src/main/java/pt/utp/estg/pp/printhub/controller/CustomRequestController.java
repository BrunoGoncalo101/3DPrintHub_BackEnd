package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.utp.estg.pp.printhub.dto.*;
import pt.utp.estg.pp.printhub.exception.InvalidFileException;
import pt.utp.estg.pp.printhub.service.CustomRequestService;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/custom-requests")
@Tag(name = "Pedidos Personalizados", description = "Criação, consulta e aprovação/rejeição de pedidos de impressão à medida")
public class CustomRequestController {

    private final CustomRequestService service;

    public CustomRequestController(CustomRequestService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Submeter pedido personalizado", description = "Cria um pedido de impressão 3D à medida associado a um ficheiro carregado e orçamento.")
    public ResponseEntity<CustomRequestResponse> create(@Valid @RequestBody CreateCustomRequestDTO dto) throws InvalidFileException {
        CustomRequestResponse response = service.createRequest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos personalizados", description = "Devolve os pedidos de impressão à medida do utilizador autenticado (ou todos, se administrador).")
    public ResponseEntity<List<CustomRequestResponse>> getAll() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Aprovar pedido personalizado", description = "Aprova o orçamento/pedido personalizado e avança o seu estado.")
    public ResponseEntity<CustomRequestResponse> approve(
            @PathVariable Integer id,
            @Valid @RequestBody ApproveCustomRequestDTO dto) throws InvalidFileException {
        return ResponseEntity.ok(service.approveRequest(id, dto));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Rejeitar pedido personalizado", description = "Rejeita um pedido personalizado com registo de motivo.")
    public ResponseEntity<CustomRequestResponse> reject(
            @PathVariable Integer id,
            @RequestBody(required = false) RejectCustomRequestDTO dto) throws InvalidFileException {
        return ResponseEntity.ok(service.rejectRequest(id, dto));
    }
}