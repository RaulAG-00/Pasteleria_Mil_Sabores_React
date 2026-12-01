package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.EstadoPedido;
import cl.pasteleria.milsabores.model.Pedido;
import java.time.LocalDateTime;
import java.util.List;

/** Datos que se devuelven de un pedido, con sus líneas y los totales calculados. */
public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNombre,
        LocalDateTime fecha,
        EstadoPedido estado,
        int subtotal,
        int descuentoPorcentaje,
        int montoDescuento,
        int total,
        List<Item> items
) {
    public record Item(
            Long productoId,
            String codigo,
            String nombre,
            int cantidad,
            int precioUnitario,
            int subtotal
    ) {
    }

    // Debe llamarse dentro de una transacción (los datos relacionados se cargan bajo demanda).
    public static PedidoResponse from(Pedido p) {
        List<Item> items = p.getDetalles().stream()
                .map(d -> new Item(
                        d.getProducto().getId(),
                        d.getProducto().getCodigo(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getPrecioUnitario() * d.getCantidad()))
                .toList();

        return new PedidoResponse(
                p.getId(),
                p.getCliente().getId(),
                p.getCliente().getNombre() + " " + p.getCliente().getApellidos(),
                p.getFecha(),
                p.getEstado(),
                p.getSubtotal(),
                p.getDescuentoPorcentaje(),
                p.getMontoDescuento(),
                p.getTotal(),
                items);
    }
}
