package cl.pasteleria.milsabores.service;

import cl.pasteleria.milsabores.dto.ClienteRequest;
import cl.pasteleria.milsabores.dto.ClienteResponse;
import cl.pasteleria.milsabores.exception.ConflictoException;
import cl.pasteleria.milsabores.exception.RecursoNoEncontradoException;
import cl.pasteleria.milsabores.exception.ReglaNegocioException;
import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.model.TipoUsuario;
import cl.pasteleria.milsabores.repository.ClienteRepository;
import cl.pasteleria.milsabores.repository.PedidoRepository;
import cl.pasteleria.milsabores.validation.RunUtil;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clientes;
    private final PedidoRepository pedidos;
    private final PasswordEncoder encoder;

    public ClienteService(ClienteRepository clientes, PedidoRepository pedidos, PasswordEncoder encoder) {
        this.clientes = clientes;
        this.pedidos = pedidos;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clientes.findAll().stream().map(ClienteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.from(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest datos) {
        String correo = datos.correo().trim().toLowerCase();
        String run = RunUtil.formatear(datos.run());

        if (clientes.existsByCorreo(correo)) {
            throw new ConflictoException("Ya existe un cliente con ese correo.");
        }
        if (clientes.existsByRun(run)) {
            throw new ConflictoException("Ya existe un cliente con ese RUN.");
        }
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un cliente.");
        }

        Cliente cliente = new Cliente();
        aplicar(cliente, datos, run, correo);
        cliente.setPassword(encoder.encode(datos.password()));
        return ClienteResponse.from(clientes.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest datos) {
        Cliente cliente = buscar(id);
        String correo = datos.correo().trim().toLowerCase();
        String run = RunUtil.formatear(datos.run());

        if (clientes.existsByCorreoAndIdNot(correo, id)) {
            throw new ConflictoException("Ya existe otro cliente con ese correo.");
        }
        if (clientes.existsByRunAndIdNot(run, id)) {
            throw new ConflictoException("Ya existe otro cliente con ese RUN.");
        }

        aplicar(cliente, datos, run, correo);
        // Si no envían contraseña, se conserva la anterior.
        if (datos.password() != null && !datos.password().isBlank()) {
            cliente.setPassword(encoder.encode(datos.password()));
        }
        return ClienteResponse.from(clientes.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        if (pedidos.existsByClienteId(id)) {
            throw new ConflictoException("No se puede eliminar el cliente porque tiene pedidos asociados.");
        }
        clientes.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un cliente con id " + id + "."));
    }

    // Copia los datos del request a la entidad (sin la contraseña).
    private void aplicar(Cliente cliente, ClienteRequest datos, String run, String correo) {
        cliente.setRun(run);
        cliente.setNombre(datos.nombre().trim());
        cliente.setApellidos(datos.apellidos().trim());
        cliente.setCorreo(correo);
        cliente.setFechaNacimiento(datos.fechaNacimiento());
        cliente.setTipoUsuario(datos.tipoUsuario() != null ? datos.tipoUsuario() : TipoUsuario.CLIENTE);
        cliente.setRegion(datos.region().trim());
        cliente.setComuna(datos.comuna().trim());
        cliente.setDireccion(datos.direccion().trim());
    }
}
