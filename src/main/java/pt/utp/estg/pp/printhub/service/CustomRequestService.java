package pt.utp.estg.pp.printhub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.utp.estg.pp.printhub.dto.*;
import pt.utp.estg.pp.printhub.entity.CustomRequest;
import pt.utp.estg.pp.printhub.entity.ModelFile;
import pt.utp.estg.pp.printhub.exception.InvalidFileException;
import pt.utp.estg.pp.printhub.model.CustomRequestStatus;
import pt.utp.estg.pp.printhub.repository.CustomRequestRepository;
import pt.utp.estg.pp.printhub.repository.ModelFileRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço responsável pela lógica de negócio dos pedidos de impressão 3D personalizados,
 * incluindo reserva e reposição preventiva de stock, máquina de estados, fila de produção e notificações.
 */
@Service
public class CustomRequestService {

    private final CustomRequestRepository customRequestRepository;
    private final ModelFileService modelFileService;
    private final ModelFileRepository modelFileRepository;
    private final StockService stockService;
    private final NotificationService notificationService;

    /**
     * Construtor com injeção de dependências do serviço de pedidos personalizados.
     *
     * @param customRequestRepository repositório JPA de pedidos personalizados
     * @param modelFileService        serviço de orçamentação e ficheiros 3D
     * @param modelFileRepository     repositório de metadados de ficheiros 3D
     * @param stockService            serviço de gestão e reserva de stock de filamento
     * @param notificationService     serviço de envio de notificações internas ao cliente
     */
    public CustomRequestService(
            CustomRequestRepository customRequestRepository,
            ModelFileService modelFileService,
            ModelFileRepository modelFileRepository,
            StockService stockService,
            NotificationService notificationService) {

        this.customRequestRepository = customRequestRepository;
        this.modelFileService = modelFileService;
        this.modelFileRepository = modelFileRepository;
        this.stockService = stockService;
        this.notificationService = notificationService;
    }

    /**
     * Cria um novo pedido personalizado no estado {@code PENDING}, calculando o orçamento estimado
     * e descontando preventivamente o filamento necessário ao stock da cor escolhida.
     *
     * @param authenticatedUserId identificador do cliente que submete o pedido
     * @param dto                 dados de criação do pedido personalizado
     * @return DTO {@link CustomRequestResponse} com os dados do pedido registado
     * @throws InvalidFileException caso o ficheiro associado não seja encontrado ou seja inválido
     */
    @Transactional
    public CustomRequestResponse createRequest(Integer authenticatedUserId, CreateCustomRequestDTO dto)
            throws InvalidFileException {

        if (dto.quantity() == null || dto.quantity() < 1) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser superior a zero."
            );
        }

        QuoteResponse quote = modelFileService.calculateQuote(
                dto.fileId(),
                dto.materialId(),
                dto.infillPercent()
        );

        BigDecimal requiredGrams = quote.estimatedWeightGrams()
                .multiply(BigDecimal.valueOf(dto.quantity()))
                .setScale(2, RoundingMode.HALF_UP);

        stockService.deductStock(
                dto.materialId(),
                dto.colorId(),
                requiredGrams
        );

        BigDecimal totalEstimatedPrice = quote.totalPrice()
                .multiply(BigDecimal.valueOf(dto.quantity()));

        CustomRequest request = new CustomRequest();

        request.setFileId(dto.fileId());
        request.setMaterialId(dto.materialId());
        request.setColorId(dto.colorId());
        request.setQuantity(dto.quantity());
        request.setInfillPercent(dto.infillPercent());
        request.setEstimatedPrice(totalEstimatedPrice);
        request.setReservedStockGrams(requiredGrams);
        request.setUserId(authenticatedUserId);
        request.setStatus(CustomRequestStatus.PENDING);

        CustomRequest saved = customRequestRepository.save(request);

        return CustomRequestResponse.from(saved);
    }

    /**
     * Regista o pagamento de um pedido personalizado aprovado ({@code APPROVED} -> {@code PAID}),
     * colocando-o na fila de produção e notificando o cliente.
     *
     * @param requestId           identificador do pedido personalizado
     * @param authenticatedUserId identificador do utilizador que efetua o pagamento
     * @return DTO {@link CustomRequestResponse} atualizado
     * @throws InvalidFileException  caso o pedido não exista
     * @throws IllegalStateException caso o utilizador não seja o autor ou o pedido não esteja aprovado
     */
    @Transactional
    public CustomRequestResponse payRequest(
            Integer requestId,
            Integer authenticatedUserId) throws InvalidFileException {

        CustomRequest request = customRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new InvalidFileException(
                        "Pedido personalizado não encontrado com ID: " + requestId
                ));

        if (!request.getUserId().equals(authenticatedUserId)) {
            throw new IllegalStateException(
                    "Não tens permissão para pagar este pedido."
            );
        }

        if (request.getStatus() != CustomRequestStatus.APPROVED) {
            throw new IllegalStateException(
                    "Apenas pedidos aprovados podem ser pagos."
            );
        }

        request.setStatus(CustomRequestStatus.PAID);
        CustomRequest saved = customRequestRepository.save(request);

        notificationService.notifyCustomRequestStatusChange(
                saved.getUserId(),
                saved.getId(),
                CustomRequestStatus.PAID,
                "Pagamento confirmado (" + saved.getFinalPrice() + " €). O teu pedido entrou na fila de produção."
        );

        return CustomRequestResponse.from(saved);
    }

    /**
     * Avança um pedido pago para o estado {@code IN_PRODUCTION} e notifica o cliente.
     *
     * @param requestId identificador do pedido personalizado
     * @return DTO {@link CustomRequestResponse} atualizado
     * @throws InvalidFileException  caso o pedido não exista
     * @throws IllegalStateException caso o pedido não esteja no estado {@code PAID}
     */
    @Transactional
    public CustomRequestResponse startProduction(Integer requestId) throws InvalidFileException {

        CustomRequest request = customRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new InvalidFileException(
                        "Pedido personalizado não encontrado com ID: " + requestId
                ));

        if (request.getStatus() != CustomRequestStatus.PAID) {
            throw new IllegalStateException(
                    "Apenas pedidos pagos podem iniciar produção."
            );
        }

        request.setStatus(CustomRequestStatus.IN_PRODUCTION);
        CustomRequest saved = customRequestRepository.save(request);

        notificationService.notifyCustomRequestStatusChange(
                saved.getUserId(),
                saved.getId(),
                CustomRequestStatus.IN_PRODUCTION,
                "A impressão 3D do teu pedido foi iniciada."
        );

        return CustomRequestResponse.from(saved);
    }

    /**
     * Conclui a produção de um pedido em curso ({@code IN_PRODUCTION} -> {@code COMPLETED}),
     * registando a data de conclusão e notificando o cliente.
     *
     * @param requestId identificador do pedido personalizado
     * @return DTO {@link CustomRequestResponse} atualizado
     * @throws InvalidFileException  caso o pedido não exista
     * @throws IllegalStateException caso o pedido não esteja no estado {@code IN_PRODUCTION}
     */
    @Transactional
    public CustomRequestResponse completeProduction(Integer requestId) throws InvalidFileException {

        CustomRequest request = customRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new InvalidFileException(
                        "Pedido personalizado não encontrado com ID: " + requestId
                ));

        if (request.getStatus() != CustomRequestStatus.IN_PRODUCTION) {
            throw new IllegalStateException(
                    "Apenas pedidos em produção podem ser marcados como concluídos."
            );
        }

        request.setStatus(CustomRequestStatus.COMPLETED);
        request.setFinishedAt(LocalDateTime.now());
        CustomRequest saved = customRequestRepository.save(request);

        notificationService.notifyCustomRequestStatusChange(
                saved.getUserId(),
                saved.getId(),
                CustomRequestStatus.COMPLETED,
                "O teu pedido personalizado está concluído e pronto para entrega/levantamento."
        );

        return CustomRequestResponse.from(saved);
    }

    /**
     * Obtém a fila de produção ordenada cronologicamente (FIFO) contendo todos os pedidos
     * nos estados {@code PAID} e {@code IN_PRODUCTION}.
     *
     * @return lista ordenada de itens {@link ProductionQueueItemDTO} para fabrico
     */
    public List<ProductionQueueItemDTO> getProductionQueue() {

        return customRequestRepository
                .findByStatusInOrderByCreatedAtAsc(
                        List.of(CustomRequestStatus.PAID, CustomRequestStatus.IN_PRODUCTION)
                )
                .stream()
                .map(req -> {

                    String fileName = modelFileRepository
                            .findById(req.getFileId())
                            .map(ModelFile::getOriginalName)
                            .orElse("ficheiro_desconhecido");

                    return new ProductionQueueItemDTO(
                            req.getId(),
                            req.getFileId(),
                            fileName,
                            req.getMaterialId(),
                            req.getColorId(),
                            req.getQuantity(),
                            req.getInfillPercent(),
                            req.getFinalPrice(),
                            req.getCreatedAt()
                    );
                })
                .toList();
    }

    /**
     * Aprova um pedido personalizado pendente ({@code PENDING} -> {@code APPROVED}),
     * definindo o preço final e notificando o cliente.
     *
     * @param requestId identificador do pedido personalizado
     * @param dto       dados de aprovação com o preço final definido pelo administrador
     * @return DTO {@link CustomRequestResponse} atualizado
     * @throws InvalidFileException  caso o pedido não exista
     * @throws IllegalStateException caso o pedido não esteja no estado {@code PENDING}
     */
    @Transactional
    public CustomRequestResponse approveRequest(
            Integer requestId,
            ApproveCustomRequestDTO dto) throws InvalidFileException {

        CustomRequest request = customRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new InvalidFileException(
                        "Pedido personalizado não encontrado com ID: " + requestId
                ));

        if (request.getStatus() != CustomRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Apenas pedidos pendentes podem ser aprovados."
            );
        }

        request.setStatus(CustomRequestStatus.APPROVED);
        request.setFinalPrice(dto.finalPrice());
        request.setFinishedAt(LocalDateTime.now());

        CustomRequest saved = customRequestRepository.save(request);

        notificationService.notifyCustomRequestStatusChange(
                saved.getUserId(),
                saved.getId(),
                CustomRequestStatus.APPROVED,
                "Preço final: " + saved.getFinalPrice() + " €."
        );

        return CustomRequestResponse.from(saved);
    }

    /**
     * Rejeita um pedido personalizado pendente ({@code PENDING} -> {@code REJECTED}),
     * repõe automaticamente o stock de filamento reservado e notifica o cliente com o motivo.
     *
     * @param requestId identificador do pedido personalizado
     * @param dto       dados opcionais com o motivo da rejeição
     * @return DTO {@link CustomRequestResponse} atualizado
     * @throws InvalidFileException  caso o pedido não exista
     * @throws IllegalStateException caso o pedido não esteja no estado {@code PENDING}
     */
    @Transactional
    public CustomRequestResponse rejectRequest(
            Integer requestId,
            RejectCustomRequestDTO dto) throws InvalidFileException {

        CustomRequest request = customRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new InvalidFileException(
                        "Pedido personalizado não encontrado com ID: " + requestId
                ));

        if (request.getStatus() != CustomRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Apenas pedidos pendentes podem ser rejeitados."
            );
        }

        BigDecimal reservedGrams = request.getReservedStockGrams();

        if (reservedGrams != null &&
                reservedGrams.compareTo(BigDecimal.ZERO) > 0) {

            stockService.restoreStock(
                    request.getMaterialId(),
                    request.getColorId(),
                    reservedGrams
            );
        }

        request.setStatus(CustomRequestStatus.REJECTED);

        request.setRejectionReason(
                dto.reason() != null
                        ? dto.reason()
                        : "Sem motivo especificado."
        );

        request.setFinishedAt(LocalDateTime.now());

        CustomRequest saved = customRequestRepository.save(request);

        notificationService.notifyCustomRequestStatusChange(
                saved.getUserId(),
                saved.getId(),
                CustomRequestStatus.REJECTED,
                saved.getRejectionReason()
        );

        return CustomRequestResponse.from(saved);
    }

    /**
     * Lista os pedidos personalizados de acordo com o perfil do utilizador.
     *
     * @param userId  identificador do utilizador autenticado
     * @param isAdmin {@code true} se o utilizador possuir perfil de administrador; {@code false} caso contrário
     * @return lista de pedidos personalizados convertidos em {@link CustomRequestResponse}
     */
    public List<CustomRequestResponse> getRequestsForUser(Integer userId, boolean isAdmin) {
        List<CustomRequest> requests = isAdmin
                ? customRequestRepository.findAll()
                : customRequestRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return requests.stream()
                .map(CustomRequestResponse::from)
                .toList();
    }
}