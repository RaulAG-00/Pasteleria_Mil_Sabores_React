package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoRequest(
        @NotNull(message = "El estado es obligatorio.")
        EstadoPedido estado
) {
}
