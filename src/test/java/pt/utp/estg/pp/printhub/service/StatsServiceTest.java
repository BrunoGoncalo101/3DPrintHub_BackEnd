package pt.utp.estg.pp.printhub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.MaterialUnits;
import pt.utp.estg.pp.printhub.dto.MaterialUsageResponse;
import pt.utp.estg.pp.printhub.dto.MonthlySalesResponse;
import pt.utp.estg.pp.printhub.dto.OrderStatusCountResponse;
import pt.utp.estg.pp.printhub.model.CustomRequestStatus;
import pt.utp.estg.pp.printhub.model.OrderStatus;
import pt.utp.estg.pp.printhub.repository.CustomRequestRepository;
import pt.utp.estg.pp.printhub.repository.OrderLineRepository;
import pt.utp.estg.pp.printhub.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderLineRepository orderLineRepository;

    @Mock
    private CustomRequestRepository customRequestRepository;

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsService(orderRepository, orderLineRepository, customRequestRepository);
    }

    @Test
    void deveContarApenasEncomendasPagasNasVendasPorMes() {
        List<MonthlySalesResponse> esperado = List.of(
                new MonthlySalesResponse(2026, 11, 3L, new BigDecimal("120.50")));
        List<OrderStatus> estadosDeVenda = List.of(
                OrderStatus.PAID, OrderStatus.PRINTING, OrderStatus.COMPLETED, OrderStatus.SHIPPED);
        when(orderRepository.salesByMonth(estadosDeVenda)).thenReturn(esperado);

        List<MonthlySalesResponse> resultado = statsService.salesByMonth();

        assertEquals(esperado, resultado);
        verify(orderRepository).salesByMonth(estadosDeVenda);
    }

    @Test
    void deveDevolverTodosOsEstadosMesmoSemEncomendas() {
        when(orderRepository.countByStatus()).thenReturn(List.of());

        List<OrderStatusCountResponse> resultado = statsService.ordersByStatus();

        assertEquals(OrderStatus.values().length, resultado.size());
        for (OrderStatusCountResponse linha : resultado) {
            assertEquals(0L, linha.count());
        }
    }

    @Test
    void deveContarEncomendasPorEstado() {
        when(orderRepository.countByStatus()).thenReturn(List.of(
                new OrderStatusCountResponse(OrderStatus.PAID, 3L),
                new OrderStatusCountResponse(OrderStatus.SHIPPED, 2L)));

        List<OrderStatusCountResponse> resultado = statsService.ordersByStatus();

        assertEquals(OrderStatus.values().length, resultado.size());
        assertEquals(3L, contagem(resultado, OrderStatus.PAID));
        assertEquals(2L, contagem(resultado, OrderStatus.SHIPPED));
        assertEquals(0L, contagem(resultado, OrderStatus.CANCELLED));
    }

    @Test
    void deveSomarEncomendasEPedidosPersonalizadosPorMaterial() {
        when(orderLineRepository.unitsByMaterial(List.of(
                OrderStatus.PAID, OrderStatus.PRINTING, OrderStatus.COMPLETED, OrderStatus.SHIPPED)))
                .thenReturn(List.of(
                        new MaterialUnits(1, "PLA", 10L),
                        new MaterialUnits(2, "PETG", 4L)));
        when(customRequestRepository.unitsByMaterial(CustomRequestStatus.APPROVED))
                .thenReturn(List.of(
                        new MaterialUnits(2, "PETG", 8L),
                        new MaterialUnits(3, "ABS", 1L)));

        List<MaterialUsageResponse> resultado = statsService.topMaterials(5);

        assertEquals(3, resultado.size());
        assertEquals("PETG", resultado.get(0).materialName());
        assertEquals(4L, resultado.get(0).orderUnits());
        assertEquals(8L, resultado.get(0).customRequestUnits());
        assertEquals(12L, resultado.get(0).totalUnits());
        assertEquals("PLA", resultado.get(1).materialName());
        assertEquals(10L, resultado.get(1).totalUnits());
        assertEquals("ABS", resultado.get(2).materialName());
        assertEquals(1L, resultado.get(2).totalUnits());
    }

    @Test
    void deveLimitarONumeroDeMateriais() {
        when(orderLineRepository.unitsByMaterial(List.of(
                OrderStatus.PAID, OrderStatus.PRINTING, OrderStatus.COMPLETED, OrderStatus.SHIPPED)))
                .thenReturn(List.of(
                        new MaterialUnits(1, "PLA", 10L),
                        new MaterialUnits(2, "PETG", 4L)));
        when(customRequestRepository.unitsByMaterial(CustomRequestStatus.APPROVED))
                .thenReturn(List.of());

        List<MaterialUsageResponse> resultado = statsService.topMaterials(1);

        assertEquals(1, resultado.size());
        assertEquals("PLA", resultado.get(0).materialName());
    }

    @Test
    void naoDeveAceitarLimiteForaDoIntervalo() {
        assertThrows(ResponseStatusException.class, () -> statsService.topMaterials(0));
        assertThrows(ResponseStatusException.class,
                () -> statsService.topMaterials(StatsService.MAX_MATERIALS_LIMIT + 1));
    }

    private long contagem(List<OrderStatusCountResponse> lista, OrderStatus estado) {
        for (OrderStatusCountResponse linha : lista) {
            if (linha.status() == estado) {
                return linha.count();
            }
        }
        throw new AssertionError("Estado em falta: " + estado);
    }
}
