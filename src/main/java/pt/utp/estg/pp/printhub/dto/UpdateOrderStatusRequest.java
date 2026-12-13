package pt.utp.estg.pp.printhub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import pt.utp.estg.pp.printhub.model.OrderStatus;

@Schema(description = "Novo estado da encomenda (só são aceites as transições permitidas)")
public record UpdateOrderStatusRequest(
        @Schema(description = "Novo estado", example = "PRINTING")
        @NotNull OrderStatus status
) {
}