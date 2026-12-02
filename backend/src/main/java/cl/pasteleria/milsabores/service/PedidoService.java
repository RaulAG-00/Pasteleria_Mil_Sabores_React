package cl.pasteleria.milsabores.service;

import cl.pasteleria.milsabores.dto.PedidoRequest;
import cl.pasteleria.milsabores.dto.PedidoResponse;
import cl.pasteleria.milsabores.exception.ConflictoException;
import cl.pasteleria.milsabores.exception.RecursoNoEncontradoException;
import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.model.DetallePedido;
import cl.pasteleria.milsabores.model.EstadoPedido;
import cl.pasteleria.milsabores.model.Pedido;
import cl.pasteleria.milsabores.model.Producto;
import cl.pasteleria.milsabores.repository.ClienteRepository;
import cl.pasteleria.milsabores.repository.PedidoRepository;
import cl.pasteleria.milsabores.repository.ProductoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los pedidos (mismas que el carrito del frontend):
 *  - No se puede pedir más unidades que el stock; al crear el pedido el stock baja.
 *  - Descuento FELICES50: 50 % si el cliente tiene 50 años o más.
 *  - Descuento DUOC: 20 % si el correo es @duoc.cl (no @profesor.duoc.cl).
 *  - Si aplican ambos se usa el mayor (no se suman).
 *  - Un pedido solo avanza de estado o se cancela; al cancelar o borrar, el stock vuelve.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;

    public PedidoService(PedidoRepository pedidos, ClienteRepository clientes, ProductoRepository productos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.productos = productos;
    }

    // Si viene clienteId, solo los pedidos de ese cliente.
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(Long clienteId) {
        List<Pedido> lista = (clienteId == null)
                ? pedidos.findAllByOrderByFechaDesc()
                : pedidos.findByClienteIdOrderByFechaDesc(clienteId);
        return lista.stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {
        return PedidoResponse.from(buscar(id));
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest datos) {
        Cliente cliente = clientes.findById(datos.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un cliente con id " + datos.clienteId() + "."));

        // Si el mismo producto viene repetido, se suman las cantidades.
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (PedidoRequest.Item item : datos.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        int subtotal = 0;
        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto producto = productos.findById(linea.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un producto con id " + linea.getKey() + "."));

            int cantidad = linea.getValue();
            if (producto.getStock() < cantidad) {
                throw new ConflictoException("Stock insuficiente de " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ").");
            }
            producto.setStock(producto.getStock() - cantidad);

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            pedido.addDetalle(detalle);

            subtotal += producto.getPrecio() * cantidad;
        }

        int porcentaje = porcentajeDescuento(cliente);
        int montoDescuento = (int) Math.round(subtotal * (porcentaje / 100.0));

        pedido.setSubtotal(subtotal);
        pedido.setDescuentoPorcentaje(porcentaje);
        pedido.setMontoDescuento(montoDescuento);
        pedido.setTotal(subtotal - montoDescuento);

        return PedidoResponse.from(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizarEstado(Long id, EstadoPedido nuevo) {
        Pedido pedido = buscar(id);
        EstadoPedido actual = pedido.getEstado();

        if (actual == nuevo) {
            return PedidoResponse.from(pedido);
        }
        if (actual == EstadoPedido.CANCELADO || actual == EstadoPedido.ENTREGADO) {
            throw new ConflictoException("Un pedido " + actual + " ya no puede cambiar de estado.");
        }
        // Se puede avanzar o cancelar, pero no retroceder (el orden es el del enum).
        if (nuevo != EstadoPedido.CANCELADO && nuevo.ordinal() < actual.ordinal()) {
            throw new ConflictoException("No se puede retroceder el estado del pedido de "
                    + actual + " a " + nuevo + ".");
        }

        if (nuevo == EstadoPedido.CANCELADO) {
            devolverStock(pedido);
        }
        pedido.setEstado(nuevo);
        return PedidoResponse.from(pedido);
    }

    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        // Si el pedido seguía activo, las unidades vuelven al stock antes de borrarlo.
        if (pedido.getEstado() != EstadoPedido.CANCELADO && pedido.getEstado() != EstadoPedido.ENTREGADO) {
            devolverStock(pedido);
        }
        pedidos.delete(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un pedido con id " + id + "."));
    }

    private void devolverStock(Pedido pedido) {
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
    }

    private int porcentajeDescuento(Cliente cliente) {
        LocalDate nacimiento = cliente.getFechaNacimiento();
        if (nacimiento != null && Period.between(nacimiento, LocalDate.now()).getYears() >= 50) {
            return 50;
        }
        // "@profesor.duoc.cl" no termina en "@duoc.cl", por eso no recibe este descuento.
        if (cliente.getCorreo().endsWith("@duoc.cl")) {
            return 20;
        }
        return 0;
    }
}
