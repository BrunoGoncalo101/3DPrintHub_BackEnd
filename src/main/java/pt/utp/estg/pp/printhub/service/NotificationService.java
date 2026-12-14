package pt.utp.estg.pp.printhub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.NotificationResponse;
import pt.utp.estg.pp.printhub.entity.Notification;
import pt.utp.estg.pp.printhub.model.CustomRequestStatus;
import pt.utp.estg.pp.printhub.model.OrderStatus;
import pt.utp.estg.pp.printhub.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço responsável pela geração, consulta e gestão de estado de leitura
 * das notificações internas enviadas aos clientes da plataforma.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notificationRepository;

    /**
     * Construtor com injeção de dependências do repositório de notificações.
     *
     * @param notificationRepository repositório JPA de notificações
     */
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Notifica o cliente registado quando o estado de uma encomenda muda.
     * Eventuais exceções internas são capturadas para não interromper nem reverter o fluxo da encomenda.
     *
     * @param userId    identificador do cliente (ignorado se {@code null}, como em encomendas de convidado)
     * @param orderId   identificador da encomenda atualizada
     * @param newStatus novo estado atribuído à encomenda
     */
    public void notifyOrderStatusChange(Integer userId, Integer orderId, OrderStatus newStatus) {
        if (userId == null) {
            return;
        }

        try {
            String title = "Atualização da Encomenda #" + orderId;
            String message = "O estado da sua encomenda #" + orderId + " foi atualizado para: " + translateOrderStatus(newStatus) + ".";

            createInternalNotification(userId, title, message, "ORDER_STATUS", orderId);
        } catch (Exception ex) {
            log.error("Falha ao criar notificação para a encomenda #{} do utilizador {}: {}",
                    orderId, userId, ex.getMessage());
        }
    }

    /**
     * Notifica o cliente quando o estado de um pedido de impressão personalizado é atualizado
     * (aprovado, rejeitado, pago, em produção ou concluído).
     *
     * @param userId    identificador do cliente proprietário do pedido
     * @param requestId identificador do pedido personalizado
     * @param newStatus novo estado do pedido personalizado
     * @param extraInfo informação adicional opcional (ex.: preço final ou motivo de rejeição)
     */
    public void notifyCustomRequestStatusChange(Integer userId, Integer requestId, CustomRequestStatus newStatus, String extraInfo) {
        if (userId == null) {
            return;
        }

        try {
            String title;
            String message;

            if (newStatus == CustomRequestStatus.APPROVED) {
                title = "Pedido Personalizado #" + requestId + " Aprovado";
                message = "O seu pedido de impressão personalizada #" + requestId + " foi aprovado. Já pode fazer o pagamento em \"Os meus pedidos\"."
                        + (extraInfo != null ? " " + extraInfo : "");
            } else if (newStatus == CustomRequestStatus.REJECTED) {
                title = "Pedido Personalizado #" + requestId + " Rejeitado";
                message = "O seu pedido de impressão personalizada #" + requestId + " foi rejeitado."
                        + (extraInfo != null ? " Motivo: " + extraInfo : "");
            } else {
                title = "Atualização do Pedido #" + requestId;
                message = "O estado do seu pedido personalizado #" + requestId + " mudou para: " + translateCustomRequestStatus(newStatus) + ".";
            }

            createInternalNotification(userId, title, message, "CUSTOM_REQUEST_STATUS", requestId);
        } catch (Exception ex) {
            log.error("Falha ao criar notificação para o pedido personalizado #{} do utilizador {}: {}",
                    requestId, userId, ex.getMessage());
        }
    }

    /**
     * Persiste uma nova notificação interna não lida na base de dados.
     *
     * @param userId      identificador do destinatário
     * @param title       título resumido da notificação
     * @param message     conteúdo detalhado da mensagem
     * @param type        categoria da notificação ({@code ORDER_STATUS} ou {@code CUSTOM_REQUEST_STATUS})
     * @param referenceId identificador da entidade associada
     */
    private void createInternalNotification(Integer userId, String title, String message, String type, Integer referenceId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
        log.info("Notificação enviada ao utilizador {} [{} - ref #{}]", userId, type, referenceId);
    }

    /**
     * Lista as notificações do utilizador autenticado ordenadas da mais recente para a mais antiga.
     *
     * @param userId     identificador do utilizador
     * @param onlyUnread se {@code true}, devolve apenas as notificações por ler
     * @return lista de {@link NotificationResponse}
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> listMyNotifications(Integer userId, boolean onlyUnread) {
        List<Notification> list = onlyUnread
                ? notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return list.stream().map(NotificationResponse::from).toList();
    }

    /**
     * Conta o número total de notificações não lidas de um utilizador.
     *
     * @param userId identificador do utilizador
     * @return quantidade de notificações por ler
     */
    @Transactional(readOnly = true)
    public long countUnread(Integer userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    /**
     * Marca uma notificação específica como lida, garantindo que pertence ao utilizador indicado.
     *
     * @param userId         identificador do utilizador
     * @param notificationId identificador da notificação
     * @return DTO {@link NotificationResponse} atualizado
     * @throws ResponseStatusException com estado 404 (Not Found) se a notificação não existir ou não pertencer ao utilizador
     */
    @Transactional
    public NotificationResponse markAsRead(Integer userId, Integer notificationId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada."));

        notification.setRead(true);
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    /**
     * Marca todas as notificações pendentes do utilizador como lidas.
     *
     * @param userId identificador do utilizador
     */
    @Transactional
    public void markAllAsRead(Integer userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    /**
     * Traduz o valor enumerado de {@link OrderStatus} para texto legível em português.
     *
     * @param status estado da encomenda
     * @return designação em português do estado
     */
    // NOVO: nome do estado do pedido personalizado em português (em vez de PAID, IN_PRODUCTION...)
    private String translateCustomRequestStatus(CustomRequestStatus status) {
        return switch (status) {
            case PENDING -> "Pendente";
            case APPROVED -> "Aprovado";
            case REJECTED -> "Rejeitado";
            case PAID -> "Pago";
            case IN_PRODUCTION -> "Em produção";
            case COMPLETED -> "Concluído";
        };
    }

    private String translateOrderStatus(OrderStatus status) {
        return switch (status) {
            case PENDING_PAYMENT -> "A aguardar pagamento";
            case PAID -> "Paga";
            case PRINTING -> "Em impressão";
            case COMPLETED -> "Concluída";
            case SHIPPED -> "Enviada";
            case CANCELLED -> "Cancelada";
        };
    }
}