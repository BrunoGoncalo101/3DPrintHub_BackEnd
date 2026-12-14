package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import pt.utp.estg.pp.printhub.model.OrderStatus;

/**
 * Dados para o administrador mudar o estado de uma encomenda.
 *
 * @param status novo estado (só são aceites as transições permitidas por {@link OrderStatus#canChangeTo(OrderStatus)})
 */
@Schema(description = "Novo estado da encomenda (só são aceites as transições permitidas)")
public record UpdateOrderStatusRequest(
        @Schema(description = "Novo estado", example = "PRINTING")
        @NotNull OrderStatus status
) {
}