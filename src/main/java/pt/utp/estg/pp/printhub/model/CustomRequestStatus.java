package pt.utp.estg.pp.printhub.model;

/**
 * Enumeração dos estados possíveis no ciclo de vida de um pedido de impressão 3D personalizado.
 */
public enum CustomRequestStatus {
    /** Pedido submetido pelo cliente, a aguardar análise e orçamentação do administrador. */
    PENDING,
    /** Orçamento aprovado pelo administrador, a aguardar pagamento por parte do cliente. */
    APPROVED,
    /** Pedido rejeitado pelo administrador (estado final, com reposição do stock reservado). */
    REJECTED,
    /** Pedido pago pelo cliente, integrado na fila de produção. */
    PAID,
    /** Peça atualmente em processo de impressão 3D. */
    IN_PRODUCTION,
    /** Impressão concluída e pronta para entrega ou levantamento (estado final). */
    COMPLETED
}