package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoRequest(
        @Schema(description = "Nuevo estado del pedido", example = "PAGADO")
        @NotNull(message = "El estado es obligatorio.")
        EstadoPedido estado
) {
}
