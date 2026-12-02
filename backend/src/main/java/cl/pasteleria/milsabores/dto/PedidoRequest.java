package cl.pasteleria.milsabores.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Datos que se reciben para crear un pedido: el cliente y la lista de productos con su cantidad. */
public record PedidoRequest(
        @NotNull(message = "El cliente es obligatorio.")
        Long clienteId,

        @NotEmpty(message = "El pedido debe tener al menos un producto.")
        @Valid
        List<Item> items
) {
    public record Item(
            @NotNull(message = "El producto es obligatorio.")
            Long productoId,

            @NotNull(message = "La cantidad es obligatoria.")
            @Min(value = 1, message = "La cantidad mínima es 1.")
            Integer cantidad
    ) {
    }
}
