package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.ClienteRequest;
import cl.pasteleria.milsabores.dto.ClienteResponse;
import cl.pasteleria.milsabores.exception.ApiError;
import cl.pasteleria.milsabores.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Gestión de clientes y usuarios del sistema. Requiere token JWT.")
// Estas respuestas aplican a todos los endpoints de la clase.
@ApiResponse(responseCode = "401", description = "Falta el token o está vencido",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "403", description = "El rol del token no tiene permiso",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class ClienteController {

    private final ClienteService servicio;

    public ClienteController(ClienteService servicio) {
        this.servicio = servicio;
    }

    // Todo lo de clientes exige token. Listar, crear, editar y eliminar: solo el administrador.
    // Ver un cliente: el administrador, o el propio cliente viendo SU ficha.
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar clientes", description = "Solo ADMINISTRADOR. Nunca incluye las contraseñas.")
    @ApiResponse(responseCode = "200", description = "Lista de clientes")
    public List<ClienteResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @seguridad.esElMismo(authentication, #id)")
    @Operation(summary = "Obtener un cliente",
            description = "ADMINISTRADOR, o el propio cliente consultando su ficha.")
    @ApiResponse(responseCode = "200", description = "El cliente")
    @ApiResponse(responseCode = "404", description = "No existe un cliente con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ClienteResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear un cliente",
            description = "Solo ADMINISTRADOR. Permite elegir el tipo de usuario. "
                    + "Para que una persona cree su propia cuenta se usa `/api/auth/registro`.")
    @ApiResponse(responseCode = "201", description = "Cliente creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe un cliente con ese correo o RUN",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Actualizar un cliente",
            description = "Solo ADMINISTRADOR. La contraseña es opcional: si no se envía, se conserva la anterior.")
    @ApiResponse(responseCode = "200", description = "Cliente actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No existe un cliente con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "El correo o RUN pertenece a otro cliente",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar un cliente",
            description = "Solo ADMINISTRADOR. No se puede eliminar un cliente que tiene pedidos.")
    @ApiResponse(responseCode = "204", description = "Cliente eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un cliente con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "El cliente tiene pedidos asociados",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
