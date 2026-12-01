package cl.pasteleria.milsabores.repository;

import cl.pasteleria.milsabores.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findAllByOrderByFechaDesc();

    List<Pedido> findByClienteIdOrderByFechaDesc(Long clienteId);

    boolean existsByClienteId(Long clienteId);
}
