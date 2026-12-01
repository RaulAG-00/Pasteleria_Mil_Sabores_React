package cl.pasteleria.milsabores.repository;

import cl.pasteleria.milsabores.model.Cliente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data genera las consultas a partir del nombre de cada método.
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);

    // Variantes para editar: ignoran al propio cliente.
    boolean existsByCorreoAndIdNot(String correo, Long id);

    boolean existsByRunAndIdNot(String run, Long id);
}
