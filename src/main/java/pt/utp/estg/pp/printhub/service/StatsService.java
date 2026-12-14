package pt.utp.estg.pp.printhub.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço que calcula as estatísticas de administração.
 * <p>Uma venda conta como tal quando a encomenda está paga, em impressão, concluída ou enviada.
 * As consultas são só de leitura.</p>
 */
@Service
public class StatsService {

    /**
     * Limite máximo de materiais que {@link #topMaterials(int)} pode devolver.
     */
    static final int MAX_MATERIALS_LIMIT = 50;

    /**
     * Estados de encomenda considerados vendas.
     */
    private static final List<OrderStatus> SALE_STATUSES = List.of(
            OrderStatus.PAID,
            OrderStatus.PRINTING,
            OrderStatus.COMPLETED,
            OrderStatus.SHIPPED
    );

    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final CustomRequestRepository customRequestRepository;

    public StatsService(OrderRepository orderRepository,
                        OrderLineRepository orderLineRepository,
                        CustomRequestRepository customRequestRepository) {
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.customRequestRepository = customRequestRepository;
    }

    /**
     * Calcula o total vendido e o número de encomendas por mês.
     *
     * @return vendas por mês, do mais antigo para o mais recente (pode vir vazia)
     */
    @Transactional(readOnly = true)
    public List<MonthlySalesResponse> salesByMonth() {
        return orderRepository.salesByMonth(SALE_STATUSES);
    }

    /**
     * Conta as encomendas em cada estado.
     * <p>Os estados sem encomendas aparecem com zero.</p>
     *
     * @return um elemento por estado de encomenda
     */
    @Transactional(readOnly = true)
    public List<OrderStatusCountResponse> ordersByStatus() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, 0L);
        }

        for (OrderStatusCountResponse row : orderRepository.countByStatus()) {
            counts.put(row.status(), row.count());
        }

        List<OrderStatusCountResponse> result = new ArrayList<>();
        for (Map.Entry<OrderStatus, Long> entry : counts.entrySet()) {
            result.add(new OrderStatusCountResponse(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    /**
     * Calcula os materiais mais utilizados.
     * <p>Soma as unidades das encomendas contadas como venda com as dos pedidos personalizados aprovados,
     * ordena por total decrescente e, em caso de empate, pelo nome do material.</p>
     *
     * @param limit número máximo de materiais a devolver, entre 1 e {@value #MAX_MATERIALS_LIMIT}
     * @return materiais mais utilizados (pode vir vazia)
     * @throws org.springframework.web.server.ResponseStatusException com estado 400 se o limite estiver fora do intervalo
     */
    @Transactional(readOnly = true)
    public List<MaterialUsageResponse> topMaterials(int limit) {
        if (limit < 1 || limit > MAX_MATERIALS_LIMIT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O limite deve estar entre 1 e " + MAX_MATERIALS_LIMIT + ".");
        }

        Map<Integer, String> names = new HashMap<>();
        Map<Integer, Long> orderUnits = new HashMap<>();
        Map<Integer, Long> requestUnits = new HashMap<>();

        for (MaterialUnits row : orderLineRepository.unitsByMaterial(SALE_STATUSES)) {
            names.put(row.materialId(), row.materialName());
            orderUnits.put(row.materialId(), row.units());
        }

        for (MaterialUnits row : customRequestRepository.unitsByMaterial(CustomRequestStatus.APPROVED)) {
            names.put(row.materialId(), row.materialName());
            requestUnits.put(row.materialId(), row.units());
        }

        List<MaterialUsageResponse> result = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : names.entrySet()) {
            long fromOrders = orderUnits.getOrDefault(entry.getKey(), 0L);
            long fromRequests = requestUnits.getOrDefault(entry.getKey(), 0L);
            result.add(new MaterialUsageResponse(
                    entry.getKey(),
                    entry.getValue(),
                    fromOrders,
                    fromRequests,
                    fromOrders + fromRequests
            ));
        }

        result.sort(Comparator.comparingLong(MaterialUsageResponse::totalUnits).reversed()
                .thenComparing(MaterialUsageResponse::materialName));

        return result.stream().limit(limit).toList();
    }
}
