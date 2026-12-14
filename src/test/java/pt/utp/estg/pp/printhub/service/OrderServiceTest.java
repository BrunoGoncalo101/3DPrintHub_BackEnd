package pt.utp.estg.pp.printhub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.AddCartItemRequest;
import pt.utp.estg.pp.printhub.dto.CreateOrderRequest;
import pt.utp.estg.pp.printhub.dto.GuestOrderRequest;
import pt.utp.estg.pp.printhub.dto.OrderResponse;
import pt.utp.estg.pp.printhub.dto.UpdateOrderStatusRequest;
import pt.utp.estg.pp.printhub.entity.CartItem;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.entity.Order;
import pt.utp.estg.pp.printhub.entity.OrderLine;
import pt.utp.estg.pp.printhub.entity.Product;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.model.OrderStatus;
import pt.utp.estg.pp.printhub.repository.CartItemRepository;
import pt.utp.estg.pp.printhub.repository.ColorRepository;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.repository.OrderRepository;
import pt.utp.estg.pp.printhub.repository.OrderStatusHistoryRepository;
import pt.utp.estg.pp.printhub.repository.ProductRepository;
import pt.utp.estg.pp.printhub.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Testes unitários de {@link OrderService} (JUnit 5 + Mockito).
 * <p>
 * Os repositórios e os serviços de stock e de notificações são substituídos por mocks.
 * Cobrem o cálculo de portes, a reserva e a falta de stock, as transições de estado,
 * a reposição de stock ao cancelar, o pagamento e a validação do contacto do convidado.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Integer USER_ID = 5;
    private static final Integer ADMIN_ID = 99;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderStatusHistoryRepository historyRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private ColorRepository colorRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private StockService stockService;

    @InjectMocks
    private OrderService orderService;

    // ---------- dados de teste ----------

    private Product product(String price) {
        Product p = new Product();
        p.setId(1);
        p.setName("Vaso Geométrico");
        p.setBasePrice(new BigDecimal(price));
        p.setActive(true);
        p.setWeightGrams(new BigDecimal("50.00"));
        return p;
    }

    private Material pla() {
        Material m = new Material();
        m.setId(1);
        m.setName("PLA");
        m.setActive(true);
        return m;
    }

    private Color branco(Material material) {
        Color c = new Color();
        c.setId(1);
        c.setName("Branco");
        c.setAvailable(true);
        c.setMaterial(material);
        return c;
    }

    private CartItem cartItem(String price, int quantity) {
        Material pla = pla();
        CartItem item = new CartItem();
        item.setProduct(product(price));
        item.setMaterial(pla);
        item.setColor(branco(pla));
        item.setQuantity(quantity);
        return item;
    }

    private User user(Integer id) {
        User u = new User();
        u.setId(id);
        u.setName("Cliente Teste");
        return u;
    }

    // Encomenda já existente, com uma linha que reservou 100 g de stock
    private Order order(OrderStatus status) {
        Material pla = pla();
        OrderLine line = new OrderLine();
        line.setProduct(product("12.99"));
        line.setMaterial(pla);
        line.setColor(branco(pla));
        line.setQuantity(2);
        line.setUnitPrice(new BigDecimal("12.99"));
        line.setGrams(new BigDecimal("100.00"));

        Order order = new Order();
        order.setStatus(status);
        order.setShippingAddress("Rua de Teste 1");
        order.setTotal(new BigDecimal("30.97"));
        order.setShippingCost(new BigDecimal("4.99"));
        order.addLine(line);
        return order;
    }

    // O save devolve a própria encomenda, como faria a base de dados
    private void saveDevolveAEncomenda() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    // ---------- createFromCart ----------

    @Test
    @DisplayName("createFromCart recusa com 400 um carrinho vazio")
    void createFromCart_carrinhoVazio_devolve400() {
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.createFromCart(USER_ID, new CreateOrderRequest("Rua de Teste 1")));

        assertEquals(400, ex.getStatusCode().value());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFromCart cobra 4,99 € de portes abaixo de 50 € e esvazia o carrinho")
    void createFromCart_abaixoDe50_cobraPortes() {
        List<CartItem> cart = List.of(cartItem("12.99", 2));
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(cart);
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user(USER_ID));
        saveDevolveAEncomenda();

        OrderResponse response = orderService.createFromCart(USER_ID, new CreateOrderRequest("Rua de Teste 1"));

        assertEquals(OrderStatus.PENDING_PAYMENT, response.status());
        assertEquals(0, new BigDecimal("25.98").compareTo(response.subtotal()));
        assertEquals(0, new BigDecimal("4.99").compareTo(response.shippingCost()));
        assertEquals(0, new BigDecimal("30.97").compareTo(response.total()));
        verify(cartItemRepository).deleteAll(cart);
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("createFromCart não cobra portes a partir de 50 €")
    void createFromCart_aPartirDe50_portesGratis() {
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of(cartItem("25.00", 2)));
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user(USER_ID));
        saveDevolveAEncomenda();

        OrderResponse response = orderService.createFromCart(USER_ID, new CreateOrderRequest("Rua de Teste 1"));

        assertEquals(0, BigDecimal.ZERO.compareTo(response.shippingCost()));
        assertEquals(0, new BigDecimal("50.00").compareTo(response.total()));
    }

    @Test
    @DisplayName("createFromCart reserva no stock peso × quantidade (2 × 50 g = 100 g)")
    void createFromCart_reservaStock() {
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of(cartItem("12.99", 2)));
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user(USER_ID));
        saveDevolveAEncomenda();

        orderService.createFromCart(USER_ID, new CreateOrderRequest("Rua de Teste 1"));

        verify(stockService).deductStock(1, 1, new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("createFromCart recusa com 409 quando não há stock e não grava a encomenda")
    void createFromCart_semStock_devolve409() {
        List<CartItem> cart = List.of(cartItem("12.99", 2));
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(cart);
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user(USER_ID));
        doThrow(new IllegalArgumentException("Stock insuficiente para realizar o pedido."))
                .when(stockService).deductStock(anyInt(), anyInt(), any());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.createFromCart(USER_ID, new CreateOrderRequest("Rua de Teste 1")));

        assertEquals(409, ex.getStatusCode().value());
        verify(orderRepository, never()).save(any());
        verify(cartItemRepository, never()).deleteAll(any());
    }

    // ---------- changeStatus ----------

    @Test
    @DisplayName("changeStatus aceita uma transição permitida (PAID → PRINTING) e regista no histórico")
    void changeStatus_transicaoPermitida() {
        Order order = order(OrderStatus.PAID);
        when(orderRepository.findById(1)).thenReturn(Optional.of(order));
        when(userRepository.getReferenceById(ADMIN_ID)).thenReturn(user(ADMIN_ID));

        OrderResponse response = orderService.changeStatus(1, ADMIN_ID, new UpdateOrderStatusRequest(OrderStatus.PRINTING));

        assertEquals(OrderStatus.PRINTING, response.status());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("changeStatus recusa com 409 uma transição proibida (SHIPPED → PAID)")
    void changeStatus_transicaoProibida_devolve409() {
        Order order = order(OrderStatus.SHIPPED);
        when(orderRepository.findById(1)).thenReturn(Optional.of(order));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.changeStatus(1, ADMIN_ID, new UpdateOrderStatusRequest(OrderStatus.PAID)));

        assertEquals(409, ex.getStatusCode().value());
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepository, never()).save(any());
        verify(historyRepository, never()).save(any());
    }

    @Test
    @DisplayName("changeStatus devolve ao stock o material reservado quando a encomenda é cancelada")
    void changeStatus_cancelar_repoeStock() {
        Order order = order(OrderStatus.PENDING_PAYMENT);
        when(orderRepository.findById(1)).thenReturn(Optional.of(order));
        when(userRepository.getReferenceById(ADMIN_ID)).thenReturn(user(ADMIN_ID));

        orderService.changeStatus(1, ADMIN_ID, new UpdateOrderStatusRequest(OrderStatus.CANCELLED));

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(stockService).restoreStock(1, 1, new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("changeStatus devolve 404 se a encomenda não existir")
    void changeStatus_encomendaInexistente_devolve404() {
        when(orderRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.changeStatus(1, ADMIN_ID, new UpdateOrderStatusRequest(OrderStatus.PAID)));

        assertEquals(404, ex.getStatusCode().value());
    }

    // ---------- pay ----------

    @Test
    @DisplayName("pay passa a encomenda de PENDING_PAYMENT para PAID e notifica o cliente")
    void pay_encomendaPorPagar_ficaPaga() {
        Order order = order(OrderStatus.PENDING_PAYMENT);
        order.setUser(user(USER_ID));
        when(orderRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.pay(USER_ID, 1);

        assertEquals(OrderStatus.PAID, response.status());
        verify(historyRepository).save(any());
        verify(notificationService).notifyOrderStatusChange(eq(USER_ID), any(), eq(OrderStatus.PAID));
    }

    @Test
    @DisplayName("pay recusa com 409 uma encomenda que já não está por pagar")
    void pay_encomendaJaPaga_devolve409() {
        Order order = order(OrderStatus.PAID);
        when(orderRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.of(order));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.pay(USER_ID, 1));

        assertEquals(409, ex.getStatusCode().value());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("pay devolve 404 quando a encomenda é de outro cliente")
    void pay_encomendaDeOutroCliente_devolve404() {
        when(orderRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.pay(USER_ID, 1));

        assertEquals(404, ex.getStatusCode().value());
    }

    // ---------- createForGuest ----------

    @Test
    @DisplayName("createForGuest recusa com 400 um convidado sem email nem telemóvel")
    void createForGuest_semContacto_devolve400() {
        GuestOrderRequest request = new GuestOrderRequest(
                "Maria Silva", "Rua do Convidado 1", null, null,
                List.of(new AddCartItemRequest(1, 1, 1, 1)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.createForGuest(request));

        assertEquals(400, ex.getStatusCode().value());
        verify(orderRepository, never()).save(any());
    }
}