package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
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
    public ResponseEntity<CustomRequestResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCustomRequestDTO dto) throws InvalidFileException {
        CustomRequestResponse response = service.createRequest(currentUserId(jwt), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos personalizados", description = "Devolve os pedidos de impressão à medida do utilizador autenticado (ou todos, se administrador).")
    public ResponseEntity<List<CustomRequestResponse>> getAll(
            @AuthenticationPrincipal Jwt jwt,
            org.springframework.security.core.Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return ResponseEntity.ok(service.getRequestsForUser(currentUserId(jwt), isAdmin));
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

    @PostMapping("/{id}/pay")
    @Operation(summary = "Pagar pedido personalizado", description = "Regista o pagamento de um pedido personalizado aprovado pelo administrador.")
    public ResponseEntity<CustomRequestResponse> pay(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt) throws InvalidFileException {
        return ResponseEntity.ok(service.payRequest(id, currentUserId(jwt)));
    }

    @PatchMapping("/{id}/start-production")
    @Operation(summary = "Iniciar produção", description = "Marca um pedido personalizado pago como em produção.")
    public ResponseEntity<CustomRequestResponse> startProduction(
            @PathVariable Integer id) throws InvalidFileException {
        return ResponseEntity.ok(service.startProduction(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Concluir produção", description = "Marca um pedido personalizado em produção como concluído.")
    public ResponseEntity<CustomRequestResponse> completeProduction(
            @PathVariable Integer id) throws InvalidFileException {
        return ResponseEntity.ok(service.completeProduction(id));
    }

    private Integer currentUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É preciso iniciar sessão.");
        }
        return Integer.valueOf(jwt.getSubject());
    }
}

