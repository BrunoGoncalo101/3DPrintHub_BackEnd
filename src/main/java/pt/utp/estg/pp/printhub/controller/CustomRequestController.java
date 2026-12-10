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

/**
 * Controlador REST responsável pela submissão, consulta, pagamento e gestão
 * do ciclo de vida dos pedidos de impressão 3D personalizados.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/custom-requests")
@Tag(name = "Pedidos Personalizados", description = "Criação, consulta e aprovação/rejeição de pedidos de impressão à medida")
public class CustomRequestController {

    private final CustomRequestService service;

    /**
     * Construtor com injeção de dependências do serviço de pedidos personalizados.
     *
     * @param service serviço que implementa a lógica de negócio dos pedidos à medida
     */
    public CustomRequestController(CustomRequestService service) {
        this.service = service;
    }

    /**
     * Submete um novo pedido de impressão 3D personalizado associado a um ficheiro carregado.
     *
     * @param jwt token JWT do cliente autenticado
     * @param dto dados do pedido (ficheiro, material, cor, quantidade e preenchimento)
     * @return resposta HTTP 201 (Created) com os detalhes do pedido criado
     * @throws InvalidFileException caso o ficheiro associado não exista ou seja inválido
     */
    @PostMapping
    @Operation(summary = "Submeter pedido personalizado", description = "Cria um pedido de impressão 3D à medida associado a um ficheiro carregado e orçamento.")
    public ResponseEntity<CustomRequestResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCustomRequestDTO dto) throws InvalidFileException {
        CustomRequestResponse response = service.createRequest(currentUserId(jwt), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista os pedidos personalizados visíveis para o utilizador atual.
     * Clientes consultam apenas os seus próprios pedidos; administradores consultam todos.
     *
     * @param jwt            token JWT do utilizador autenticado
     * @param authentication contexto de autenticação Spring Security com as permissões do utilizador
     * @return resposta HTTP 200 (OK) com a lista de pedidos personalizados
     */
    @GetMapping
    @Operation(summary = "Listar pedidos personalizados", description = "Devolve os pedidos de impressão à medida do utilizador autenticado (ou todos, se administrador).")
    public ResponseEntity<List<CustomRequestResponse>> getAll(
            @AuthenticationPrincipal Jwt jwt,
            org.springframework.security.core.Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return ResponseEntity.ok(service.getRequestsForUser(currentUserId(jwt), isAdmin));
    }

    /**
     * Aprova um pedido personalizado pendente e define o respetivo preço final.
     *
     * @param id  identificador do pedido personalizado
     * @param dto objeto contendo o preço final aprovado pelo administrador
     * @return resposta HTTP 200 (OK) com o pedido atualizado no estado {@code APPROVED}
     * @throws InvalidFileException caso o pedido não seja encontrado
     */
    @PatchMapping("/{id}/approve")
    @Operation(summary = "Aprovar pedido personalizado", description = "Aprova o orçamento/pedido personalizado e avança o seu estado.")
    public ResponseEntity<CustomRequestResponse> approve(
            @PathVariable Integer id,
            @Valid @RequestBody ApproveCustomRequestDTO dto) throws InvalidFileException {
        return ResponseEntity.ok(service.approveRequest(id, dto));
    }

    /**
     * Rejeita um pedido personalizado pendente, registando o motivo e devolvendo o stock reservado.
     *
     * @param id  identificador do pedido personalizado
     * @param dto objeto opcional com a justificação da rejeição
     * @return resposta HTTP 200 (OK) com o pedido atualizado no estado {@code REJECTED}
     * @throws InvalidFileException caso o pedido não seja encontrado
     */
    @PatchMapping("/{id}/reject")
    @Operation(summary = "Rejeitar pedido personalizado", description = "Rejeita um pedido personalizado com registo de motivo.")
    public ResponseEntity<CustomRequestResponse> reject(
            @PathVariable Integer id,
            @RequestBody(required = false) RejectCustomRequestDTO dto) throws InvalidFileException {
        return ResponseEntity.ok(service.rejectRequest(id, dto));
    }

    /**
     * Efetua o pagamento simulado de um pedido personalizado aprovado,
     * integrando-o na fila de produção.
     *
     * @param id  identificador do pedido personalizado
     * @param jwt token JWT do cliente proprietário do pedido
     * @return resposta HTTP 200 (OK) com o pedido atualizado no estado {@code PAID}
     * @throws InvalidFileException caso o pedido não seja encontrado
     */
    @PostMapping("/{id}/pay")
    @Operation(summary = "Pagar pedido personalizado", description = "Regista o pagamento de um pedido personalizado aprovado pelo administrador.")
    public ResponseEntity<CustomRequestResponse> pay(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt) throws InvalidFileException {
        return ResponseEntity.ok(service.payRequest(id, currentUserId(jwt)));
    }

    /**
     * Inicia o fabrico de um pedido personalizado já pago, transitando-o para {@code IN_PRODUCTION}.
     *
     * @param id identificador do pedido personalizado
     * @return resposta HTTP 200 (OK) com o pedido atualizado
     * @throws InvalidFileException caso o pedido não seja encontrado
     */
    @PatchMapping("/{id}/start-production")
    @Operation(summary = "Iniciar produção", description = "Marca um pedido personalizado pago como em produção.")
    public ResponseEntity<CustomRequestResponse> startProduction(
            @PathVariable Integer id) throws InvalidFileException {
        return ResponseEntity.ok(service.startProduction(id));
    }

    /**
     * Conclui a produção de um pedido personalizado em fabrico, transitando-o para {@code COMPLETED}.
     *
     * @param id identificador do pedido personalizado
     * @return resposta HTTP 200 (OK) com o pedido atualizado
     * @throws InvalidFileException caso o pedido não seja encontrado
     */
    @PatchMapping("/{id}/complete")
    @Operation(summary = "Concluir produção", description = "Marca um pedido personalizado em produção como concluído.")
    public ResponseEntity<CustomRequestResponse> completeProduction(
            @PathVariable Integer id) throws InvalidFileException {
        return ResponseEntity.ok(service.completeProduction(id));
    }

    /**
     * Extrai o identificador numérico do utilizador a partir do subject do token JWT.
     *
     * @param jwt token JWT autenticado
     * @return identificador do utilizador
     * @throws ResponseStatusException com estado 401 (Unauthorized) se o token for nulo ou inválido
     */
    private Integer currentUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É preciso iniciar sessão.");
        }
        return Integer.valueOf(jwt.getSubject());
    }
}