package pt.utp.estg.pp.printhub.model;

/**
 * Estados possíveis no ciclo de vida de uma encomenda.
 * <p>
 * As transições permitidas são validadas por {@link #canChangeTo(OrderStatus)}:
 * <ul>
 * <li>{@code PENDING_PAYMENT} → {@code PAID} ou {@code CANCELLED}</li>
 * <li>{@code PAID} → {@code PRINTING} ou {@code CANCELLED}</li>
 * <li>{@code PRINTING} → {@code COMPLETED}</li>
 * <li>{@code COMPLETED} → {@code SHIPPED}</li>
 * </ul>
 * {@code SHIPPED} e {@code CANCELLED} são estados finais.
 */
public enum OrderStatus {

    /** Encomenda criada, a aguardar pagamento (estado inicial). */
    PENDING_PAYMENT,


    /** Encomenda paga, a aguardar o início da impressão. */
    PAID,


    /** Peças da encomenda em impressão 3D. */
    PRINTING,


    /** Impressão concluída, a aguardar expedição. */
    COMPLETED,


    /** Encomenda expedida para o cliente (estado final). */
    SHIPPED,


    /** Encomenda cancelada, com reposição do stock reservado (estado final). */
    CANCELLED;

    /**
     * Indica se a encomenda pode passar do estado atual para o estado indicado.
     *
     * @param next estado para o qual se pretende mudar
     * @return {@code true} se a transição for permitida, {@code false} caso contrário
     */
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case PENDING_PAYMENT -> next == PAID || next == CANCELLED;
            case PAID -> next == PRINTING || next == CANCELLED;
            case PRINTING -> next == COMPLETED;
            case COMPLETED -> next == SHIPPED;
            case SHIPPED, CANCELLED -> false;
        };
    }
}