package pt.utp.estg.pp.printhub.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.CreateOrderRequest;
import pt.utp.estg.pp.printhub.dto.OrderLineResponse;
import pt.utp.estg.pp.printhub.dto.OrderResponse;
import pt.utp.estg.pp.printhub.dto.OrderStatusHistoryResponse;
import pt.utp.estg.pp.printhub.dto.UpdateOrderStatusRequest;
import pt.utp.estg.pp.printhub.entity.CartItem;
import pt.utp.estg.pp.printhub.entity.Order;
import pt.utp.estg.pp.printhub.entity.OrderLine;
import pt.utp.estg.pp.printhub.entity.OrderStatusHistory;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.OrderStatus;
import pt.utp.estg.pp.printhub.repository.CartItemRepository;
import pt.utp.estg.pp.printhub.repository.OrderRepository;
import pt.utp.estg.pp.printhub.repository.OrderStatusHistoryRepository;
import pt.utp.estg.pp.printhub.repository.UserRepository;
import pt.utp.estg.pp.printhub.dto.AdminOrderSummaryResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pt.utp.estg.pp.printhub.dto.CustomerOrderSummaryResponse;
import pt.utp.estg.pp.printhub.dto.OrderDetailResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import pt.utp.estg.pp.printhub.dto.AddCartItemRequest;
import pt.utp.estg.pp.printhub.dto.GuestOrderRequest;
import pt.utp.estg.pp.printhub.dto.GuestPaymentRequest;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.entity.Product;
import pt.utp.estg.pp.printhub.repository.ColorRepository;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.repository.ProductRepository;

/**
 * Serviço com a lógica de negócio das encomendas e dos pagamentos.
 * <p>
 * Responsável por:
 * <ul>
 * <li>criar encomendas a partir do carrinho do cliente ou como convidado;</li>
 * <li>calcular os portes ({@code 4,99 €} abaixo de {@code 50 €}, gratuitos a partir daí);</li>
 * <li>reservar o filamento no stock ao criar e devolvê-lo ao cancelar;</li>
 * <li>simular o pagamento e validar as mudanças de estado ({@link OrderStatus#canChangeTo(OrderStatus)});</li>
 * <li>registar o histórico de estados e notificar o cliente com conta.</li>
 * </ul>
 */
@Service
public class OrderService {

    /** Valor dos portes quando a encomenda não atinge o mínimo para portes grátis. */
    private static final BigDecimal SHIPPING_COST = new BigDecimal("4.99");

    /** Valor dos produtos a partir do qual os portes são gratuitos. */
    private static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("50.00");

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final ProductRepository productRepository;
    private final MaterialRepository materialRepository;
    private final ColorRepository colorRepository;
    private final NotificationService notificationService;
    private final StockService stockService;

    /**
     * Construtor com injeção de dependências.
     *
     * @param orderRepository     repositório das encomendas
     * @param cartItemRepository  repositório dos itens do carrinho
     * @param userRepository      repositório dos utilizadores
     * @param historyRepository   repositório do histórico de estados
     * @param productRepository   repositório dos produtos
     * @param materialRepository  repositório dos materiais
     * @param colorRepository     repositório das cores
     * @param notificationService serviço de notificações internas ao cliente
     * @param stockService        serviço de gestão do stock de filamento
     */
    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        UserRepository userRepository,
                        OrderStatusHistoryRepository historyRepository,
                        ProductRepository productRepository,
                        MaterialRepository materialRepository,
                        ColorRepository colorRepository,
                        NotificationService notificationService,
                        StockService stockService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.productRepository = productRepository;
        this.materialRepository = materialRepository;
        this.colorRepository = colorRepository;
        this.notificationService = notificationService;
        this.stockService = stockService;
    }

    /**
     * Cria uma encomenda com os itens do carrinho do cliente, reserva o filamento necessário,
     * calcula os portes e o total, regista o primeiro estado no histórico e esvazia o carrinho.
     * A encomenda fica no estado {@link OrderStatus#PENDING_PAYMENT}.
     * <p>
     * Corre numa única transação: se alguma linha falhar (por exemplo, por falta de stock),
     * nada é gravado e o carrinho mantém-se.
     *
     * @param userId  identificador do cliente
     * @param request morada de entrega
     * @return encomenda criada
     * @throws ResponseStatusException 400 se o carrinho estiver vazio ou um produto já não estiver disponível;
     *                                 409 se não houver stock suficiente
     */
    @Transactional
    public OrderResponse createFromCart(Integer userId, CreateOrderRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O carrinho está vazio.");
        }

        Order order = new Order();
        order.setUser(userRepository.getReferenceById(userId));
        order.setShippingAddress(request.shippingAddress());

        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            if (!Boolean.TRUE.equals(item.getProduct().getActive())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O produto " + item.getProduct().getName() + " já não está disponível.");
            }

            OrderLine line = new OrderLine();
            line.setProduct(item.getProduct());
            line.setMaterial(item.getMaterial());
            line.setColor(item.getColor());
            line.setQuantity(item.getQuantity());
            line.setUnitPrice(item.getProduct().getBasePrice());
            reserveStock(line);
            order.addLine(line);

            BigDecimal subtotal = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            itemsTotal = itemsTotal.add(subtotal);
        }

        BigDecimal shipping = calculateShipping(itemsTotal);
        order.setShippingCost(shipping);
        order.setTotal(itemsTotal.add(shipping));
        Order saved = orderRepository.save(order);

        // Primeiro registo do histórico: a encomenda nasce "por pagar"
        saveHistory(saved, null, OrderStatus.PENDING_PAYMENT, saved.getUser());

        cartItemRepository.deleteAll(cartItems);

        return toResponse(saved);
    }

    /**
     * Muda o estado de uma encomenda (operação do administrador), se a transição for permitida.
     * Ao cancelar, o filamento reservado volta ao stock. A mudança fica no histórico
     * e o cliente com conta é notificado.
     *
     * @param orderId identificador da encomenda
     * @param adminId identificador do administrador que faz a mudança
     * @param request novo estado
     * @return encomenda atualizada
     * @throws ResponseStatusException 404 se a encomenda não existir; 409 se a transição não for permitida
     */
    @Transactional
    public OrderResponse changeStatus(Integer orderId, Integer adminId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada."));

        OrderStatus current = order.getStatus();
        OrderStatus next = request.status();

        if (!current.canChangeTo(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível passar de " + current + " para " + next + ".");
        }

        order.setStatus(next);
        orderRepository.save(order);

        // Encomenda cancelada: o material reservado volta ao stock
        if (next == OrderStatus.CANCELLED) {
            releaseStock(order);
        }

        saveHistory(order, current, next, userRepository.getReferenceById(adminId));

        if (order.getUser() != null) {
            notificationService.notifyOrderStatusChange(order.getUser().getId(), order.getId(), next);
        }

        return toResponse(order);
    }

    /**
     * Simula o pagamento de uma encomenda do cliente ({@code PENDING_PAYMENT} → {@code PAID}).
     * Não há cobrança real. A mudança fica no histórico e o cliente é notificado.
     *
     * @param userId  identificador do cliente
     * @param orderId identificador da encomenda
     * @return encomenda paga
     * @throws ResponseStatusException 404 se a encomenda não existir ou for de outro cliente;
     *                                 409 se já não estiver por pagar
     */
    @Transactional
    public OrderResponse pay(Integer userId, Integer orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada."));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta encomenda já não está por pagar.");
        }

        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        saveHistory(order, OrderStatus.PENDING_PAYMENT, OrderStatus.PAID, order.getUser());

        if (order.getUser() != null) {
            notificationService.notifyOrderStatusChange(order.getUser().getId(), order.getId(), OrderStatus.PAID);
        }

        return toResponse(order);
    }

    /**
     * Lista as encomendas para o administrador, com filtros opcionais por estado e por datas.
     * As encomendas de convidado aparecem como "&lt;nome&gt; (convidado)".
     *
     * @param status estado pretendido, ou {@code null} para todos
     * @param from   data inicial (inclusive), ou {@code null}
     * @param to     data final (inclusive), ou {@code null}
     * @return resumo das encomendas, da mais recente para a mais antiga
     * @throws ResponseStatusException 400 se a data inicial for depois da data final
     */
    @Transactional(readOnly = true)
    public List<AdminOrderSummaryResponse> searchForAdmin(OrderStatus status, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial não pode ser depois da data final.");
        }

        LocalDateTime fromTime = null;
        if (from != null) {
            fromTime = from.atStartOfDay();
        }

        LocalDateTime toTime = null;
        if (to != null) {
            toTime = to.plusDays(1).atStartOfDay();
        }

        List<AdminOrderSummaryResponse> result = new ArrayList<>();

        for (Order order : orderRepository.search(status, fromTime, toTime)) {
            String customerName = "Convidado";
            if (order.getGuestName() != null) {
                customerName = order.getGuestName() + " (convidado)";
            }
            String customerEmail = order.getGuestEmail();
            if (order.getUser() != null) {
                customerName = order.getUser().getName();
                customerEmail = order.getUser().getEmail();
            }

            result.add(new AdminOrderSummaryResponse(
                    order.getId(),
                    customerName,
                    customerEmail,
                    order.getStatus(),
                    order.getTotal(),
                    order.getCreatedAt(),
                    order.getLines().size()
            ));
        }

        return result;
    }

    /**
     * Lista as encomendas do cliente, da mais recente para a mais antiga.
     *
     * @param userId identificador do cliente
     * @return resumo das encomendas (pode vir vazio)
     */
    @Transactional(readOnly = true)
    public List<CustomerOrderSummaryResponse> listMine(Integer userId) {
        List<CustomerOrderSummaryResponse> result = new ArrayList<>();

        for (Order order : orderRepository.findByUserIdOrderByCreatedAtDesc(userId)) {
            result.add(new CustomerOrderSummaryResponse(
                    order.getId(),
                    order.getStatus(),
                    order.getTotal(),
                    order.getCreatedAt(),
                    order.getLines().size()
            ));
        }

        return result;
    }

    /**
     * Devolve o detalhe de uma encomenda do cliente: linhas, portes, total e histórico de estados.
     *
     * @param userId  identificador do cliente
     * @param orderId identificador da encomenda
     * @return detalhe da encomenda
     * @throws ResponseStatusException 404 se a encomenda não existir ou for de outro cliente
     */
    @Transactional(readOnly = true)
    public OrderDetailResponse getMine(Integer userId, Integer orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada."));

        return new OrderDetailResponse(toResponse(order), getHistory(orderId));
    }

    /**
     * Cria uma encomenda sem conta (convidado). Os produtos vêm no pedido, porque o carrinho
     * do convidado fica no frontend. Reserva o filamento, calcula os portes e o total.
     * A encomenda fica no estado {@link OrderStatus#PENDING_PAYMENT}.
     *
     * @param request nome, morada, contacto (email e/ou telefone) e produtos
     * @return encomenda criada
     * @throws ResponseStatusException 400 se não houver contacto ou a cor não pertencer ao material;
     *                                 404 se um produto, material ou cor não existir;
     *                                 409 se não houver stock suficiente
     */
    @Transactional
    public OrderResponse createForGuest(GuestOrderRequest request) {
        boolean hasEmail = request.email() != null && !request.email().isBlank();
        boolean hasPhone = request.phone() != null && !request.phone().isBlank();

        if (!hasEmail && !hasPhone) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique um email ou um número de telemóvel.");
        }

        Order order = new Order();
        order.setShippingAddress(request.shippingAddress());
        order.setGuestName(request.name().trim());
        if (hasEmail) {
            order.setGuestEmail(request.email().trim());
        }
        if (hasPhone) {
            order.setGuestPhone(request.phone().trim());
        }

        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (AddCartItemRequest item : request.items()) {
            Product product = productRepository.findById(item.productId())
                    .filter(p -> Boolean.TRUE.equals(p.getActive()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));

            Material material = materialRepository.findById(item.materialId())
                    .filter(m -> Boolean.TRUE.equals(m.getActive()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Material não encontrado."));

            Color color = colorRepository.findById(item.colorId())
                    .filter(c -> Boolean.TRUE.equals(c.getAvailable()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cor não encontrada."));

            if (!color.getMaterial().getId().equals(material.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A cor não pertence ao material escolhido.");
            }

            OrderLine line = new OrderLine();
            line.setProduct(product);
            line.setMaterial(material);
            line.setColor(color);
            line.setQuantity(item.quantity());
            line.setUnitPrice(product.getBasePrice());
            reserveStock(line);
            order.addLine(line);

            BigDecimal subtotal = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            itemsTotal = itemsTotal.add(subtotal);
        }

        BigDecimal shipping = calculateShipping(itemsTotal);
        order.setShippingCost(shipping);
        order.setTotal(itemsTotal.add(shipping));
        Order saved = orderRepository.save(order);

        // Sem utilizador: no histórico, "alterado por" fica vazio
        saveHistory(saved, null, OrderStatus.PENDING_PAYMENT, null);

        return toResponse(saved);
    }

    /**
     * Simula o pagamento de uma encomenda de convidado ({@code PENDING_PAYMENT} → {@code PAID}).
     * O convidado tem de indicar o mesmo email ou telefone usado na criação.
     *
     * @param orderId identificador da encomenda
     * @param request contacto do convidado
     * @return encomenda paga
     * @throws ResponseStatusException 404 se a encomenda não existir, não for de convidado ou o contacto não corresponder;
     *                                 409 se já não estiver por pagar
     */
    @Transactional
    public OrderResponse payAsGuest(Integer orderId, GuestPaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUser() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada."));

        String contact = request.contact().trim();
        boolean matches = contact.equalsIgnoreCase(order.getGuestEmail()) || contact.equals(order.getGuestPhone());

        if (!matches) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada.");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta encomenda já não está por pagar.");
        }

        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        saveHistory(order, OrderStatus.PENDING_PAYMENT, OrderStatus.PAID, null);

        return toResponse(order);
    }

    /**
     * Devolve todas as mudanças de estado de uma encomenda, da mais antiga para a mais recente.
     *
     * @param orderId identificador da encomenda
     * @return histórico de estados
     * @throws ResponseStatusException 404 se a encomenda não existir
     */
    @Transactional(readOnly = true)
    public List<OrderStatusHistoryResponse> getHistory(Integer orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada.");
        }

        List<OrderStatusHistoryResponse> result = new ArrayList<>();

        for (OrderStatusHistory h : historyRepository.findByOrderIdOrderByChangedAtAsc(orderId)) {
            String changedBy = null;
            if (h.getChangedBy() != null) {
                changedBy = h.getChangedBy().getName();
            }

            result.add(new OrderStatusHistoryResponse(
                    h.getPreviousStatus(),
                    h.getNewStatus(),
                    changedBy,
                    h.getChangedAt()
            ));
        }

        return result;
    }

    /**
     * Grava um registo no histórico de estados (usado ao criar a encomenda e ao mudar o estado).
     *
     * @param order     encomenda
     * @param previous  estado anterior, ou {@code null} na criação
     * @param next      novo estado
     * @param changedBy quem fez a mudança, ou {@code null} se foi um convidado
     */
    private void saveHistory(Order order, OrderStatus previous, OrderStatus next, User changedBy) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setChangedBy(changedBy);
        historyRepository.save(history);
    }

    /**
     * Reserva o filamento de uma linha: peso do produto × quantidade, descontado no stock
     * da cor e do material escolhidos. As gramas reservadas ficam guardadas na linha.
     *
     * @param line linha da encomenda
     * @throws ResponseStatusException 409 se não houver stock suficiente
     */
    private void reserveStock(OrderLine line) {
        BigDecimal grams = line.getProduct().getWeightGrams()
                .multiply(BigDecimal.valueOf(line.getQuantity()));

        try {
            stockService.deductStock(line.getMaterial().getId(), line.getColor().getId(), grams);
        } catch (IllegalArgumentException | NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuficiente para " + line.getProduct().getName()
                            + " (" + line.getMaterial().getName() + ", " + line.getColor().getName() + ").");
        }

        line.setGrams(grams);
    }

    /**
     * Devolve ao stock o filamento reservado em cada linha da encomenda (usado ao cancelar).
     *
     * @param order encomenda cancelada
     */
    private void releaseStock(Order order) {
        for (OrderLine line : order.getLines()) {
            BigDecimal grams = line.getGrams();
            if (grams != null && grams.compareTo(BigDecimal.ZERO) > 0) {
                stockService.restoreStock(line.getMaterial().getId(), line.getColor().getId(), grams);
            }
        }
    }

    /**
     * Calcula os portes: gratuitos a partir de 50 €, senão 4,99 €.
     *
     * @param itemsTotal soma dos produtos da encomenda
     * @return valor dos portes
     */
    private BigDecimal calculateShipping(BigDecimal itemsTotal) {
        if (itemsTotal.compareTo(FREE_SHIPPING_FROM) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_COST;
    }

    /**
     * Converte uma encomenda no DTO devolvido pela API, calculando o subtotal de cada linha
     * e o subtotal dos produtos.
     *
     * @param order encomenda
     * @return DTO com os dados da encomenda e as linhas
     */
    private OrderResponse toResponse(Order order) {
        List<OrderLineResponse> lines = new ArrayList<>();
        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (OrderLine line : order.getLines()) {
            BigDecimal subtotal = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            itemsTotal = itemsTotal.add(subtotal);
            lines.add(new OrderLineResponse(
                    line.getProduct().getId(),
                    line.getProduct().getName(),
                    line.getMaterial().getName(),
                    line.getColor().getName(),
                    line.getQuantity(),
                    line.getUnitPrice(),
                    subtotal
            ));
        }

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                itemsTotal,
                order.getShippingCost(),
                order.getTotal(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                lines
        );
    }
}