package pt.utp.estg.pp.printhub.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários das regras de transição de estado de {@link OrderStatus}
 * (método {@link OrderStatus#canChangeTo(OrderStatus)}).
 */
class OrderStatusTest {

    @Test
    @DisplayName("Permite o caminho normal PENDING_PAYMENT → PAID → PRINTING → COMPLETED → SHIPPED")
    void caminhoNormal_ePermitido() {
        assertTrue(OrderStatus.PENDING_PAYMENT.canChangeTo(OrderStatus.PAID));
        assertTrue(OrderStatus.PAID.canChangeTo(OrderStatus.PRINTING));
        assertTrue(OrderStatus.PRINTING.canChangeTo(OrderStatus.COMPLETED));
        assertTrue(OrderStatus.COMPLETED.canChangeTo(OrderStatus.SHIPPED));
    }

    @Test
    @DisplayName("Só permite cancelar antes de entrar em impressão")
    void cancelar_soAntesDaImpressao() {
        assertTrue(OrderStatus.PENDING_PAYMENT.canChangeTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.PAID.canChangeTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.PRINTING.canChangeTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.COMPLETED.canChangeTo(OrderStatus.CANCELLED));
    }

    @Test
    @DisplayName("Não permite saltar estados nem andar para trás")
    void saltarOuRecuar_naoEPermitido() {
        assertFalse(OrderStatus.PENDING_PAYMENT.canChangeTo(OrderStatus.SHIPPED));
        assertFalse(OrderStatus.PAID.canChangeTo(OrderStatus.PENDING_PAYMENT));
        assertFalse(OrderStatus.PRINTING.canChangeTo(OrderStatus.PAID));
    }

    @Test
    @DisplayName("SHIPPED e CANCELLED são estados finais")
    void estadosFinais_naoMudam() {
        for (OrderStatus next : OrderStatus.values()) {
            assertFalse(OrderStatus.SHIPPED.canChangeTo(next));
            assertFalse(OrderStatus.CANCELLED.canChangeTo(next));
        }
    }
}