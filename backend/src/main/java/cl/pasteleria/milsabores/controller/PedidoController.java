package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.ActualizarEstadoRequest;
import cl.pasteleria.milsabores.dto.PedidoRequest;
import cl.pasteleria.milsabores.dto.PedidoResponse;
import cl.pasteleria.milsabores.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    // GET /api/pedidos  o  GET /api/pedidos?clienteId=3
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) Long clienteId) {
        return servicio.listar(clienteId);
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest datos) {
        return servicio.crear(datos);
    }

    // Editar un pedido = cambiar su estado (las líneas no se modifican para cuidar el stock).
    @PutMapping("/{id}/estado")
    public PedidoResponse actualizarEstado(@PathVariable Long id,
                                           @Valid @RequestBody ActualizarEstadoRequest datos) {
        return servicio.actualizarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
