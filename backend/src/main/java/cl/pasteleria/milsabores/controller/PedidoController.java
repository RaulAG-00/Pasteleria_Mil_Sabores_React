package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.ActualizarEstadoRequest;
import cl.pasteleria.milsabores.dto.PedidoRequest;
import cl.pasteleria.milsabores.dto.PedidoResponse;
import cl.pasteleria.milsabores.exception.ApiError;
import cl.pasteleria.milsabores.security.Seguridad;
import cl.pasteleria.milsabores.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
@Tag(name = "Pedidos", description = "Compras de los clientes. Requiere token JWT: cada cliente solo ve y crea "
        + "los suyos; ADMINISTRADOR y VENDEDOR ven todos.")
// Estas respuestas aplican a todos los endpoints de la clase.
@ApiResponse(responseCode = "401", description = "Falta el token o está vencido",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "403", description = "El rol del token no tiene permiso o el pedido es de otro cliente",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class PedidoController {

    private final PedidoService servicio;
    private final Seguridad seguridad;

    public PedidoController(PedidoService servicio, Seguridad seguridad) {
        this.servicio = servicio;
        this.seguridad = seguridad;
    }

    // GET /api/pedidos  o  GET /api/pedidos?clienteId=3
    // Administrador y vendedor ven todos; un cliente solo ve los SUYOS.
    @GetMapping
    @Operation(summary = "Listar pedidos",
            description = "ADMINISTRADOR y VENDEDOR ven todos (más recientes primero) y pueden filtrar por cliente. "
                    + "Un CLIENTE siempre recibe solo los suyos.")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos")
    public List<PedidoResponse> listar(
            @Parameter(description = "Id del cliente (solo lo usa el personal)", example = "3")
            @RequestParam(required = false) Long clienteId,
            @Parameter(hidden = true) Authentication auth) {
        if (seguridad.esPersonal(auth)) {
            return servicio.listar(clienteId);
        }
        return servicio.listar(seguridad.idObligatorio(auth));
    }

    // Un cliente solo puede ver sus propios pedidos.
    @GetMapping("/{id}")
    @Operation(summary = "Obtener un pedido",
            description = "El cliente dueño del pedido, o ADMINISTRADOR / VENDEDOR.")
    @ApiResponse(responseCode = "200", description = "El pedido")
    @ApiResponse(responseCode = "404", description = "No existe un pedido con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public PedidoResponse obtener(@PathVariable Long id, @Parameter(hidden = true) Authentication auth) {
        PedidoResponse pedido = servicio.obtener(id);
        seguridad.exigirPropietarioOPersonal(auth, pedido.clienteId());
        return pedido;
    }

    // Un cliente solo puede crear pedidos a su nombre (el personal puede crearlos para cualquiera).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un pedido",
            description = "Descuenta el stock y calcula descuentos (FELICES50 y DUOC) y el total. "
                    + "Un CLIENTE solo puede crear pedidos a su nombre.")
    @ApiResponse(responseCode = "201", description = "Pedido creado con sus totales")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "El cliente o un producto no existe",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Stock insuficiente",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest datos,
                                @Parameter(hidden = true) Authentication auth) {
        seguridad.exigirPropietarioOPersonal(auth, datos.clienteId());
        return servicio.crear(datos);
    }

    // Editar un pedido = cambiar su estado (las líneas no se modifican para cuidar el stock).
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    @Operation(summary = "Cambiar el estado de un pedido",
            description = "ADMINISTRADOR o VENDEDOR. Flujo: PENDIENTE → PAGADO → ENVIADO → ENTREGADO, "
                    + "o CANCELADO (devuelve el stock).")
    @ApiResponse(responseCode = "200", description = "Pedido con el nuevo estado")
    @ApiResponse(responseCode = "400", description = "Estado inválido o transición no permitida",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No existe un pedido con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public PedidoResponse actualizarEstado(@PathVariable Long id,
                                           @Valid @RequestBody ActualizarEstadoRequest datos) {
        return servicio.actualizarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar un pedido",
            description = "Solo ADMINISTRADOR. Si el pedido estaba activo, las unidades vuelven al stock.")
    @ApiResponse(responseCode = "204", description = "Pedido eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un pedido con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
