package cl.pasteleria.milsabores.repository;

import cl.pasteleria.milsabores.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    // Sirve para no permitir borrar un producto que ya aparece en algún pedido.
    boolean existsByProductoId(Long productoId);
}
