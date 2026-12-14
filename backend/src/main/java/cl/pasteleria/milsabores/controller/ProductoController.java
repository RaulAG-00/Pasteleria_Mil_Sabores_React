package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.ProductoRequest;
import cl.pasteleria.milsabores.dto.ProductoResponse;
import cl.pasteleria.milsabores.exception.ApiError;
import cl.pasteleria.milsabores.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo de productos. La consulta es pública; "
        + "crear, editar y eliminar requiere ser ADMINISTRADOR.")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    // Las consultas (GET) son públicas para que el catálogo se vea sin iniciar sesión.
    // Crear, editar y eliminar exigen ser ADMINISTRADOR (regla en config/SecurityConfig).

    // GET /api/productos  o  GET /api/productos?categoria=Productos Veganos
    @GetMapping
    @SecurityRequirements // público: no pide token
    @Operation(summary = "Listar productos", description = "Público. Se puede filtrar por categoría.")
    @ApiResponse(responseCode = "200", description = "Lista de productos")
    public List<ProductoResponse> listar(
            @Parameter(description = "Nombre exacto de la categoría", example = "Productos Veganos")
            @RequestParam(required = false) String categoria) {
        return servicio.listar(categoria);
    }

    @GetMapping("/{id}")
    @SecurityRequirements // público: no pide token
    @Operation(summary = "Obtener un producto por id", description = "Público.")
    @ApiResponse(responseCode = "200", description = "El producto")
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ProductoResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    // GET /api/productos/codigo/TC001
    @GetMapping("/codigo/{codigo}")
    @SecurityRequirements // público: no pide token
    @Operation(summary = "Obtener un producto por código", description = "Público. Ejemplo de código: TC001.")
    @ApiResponse(responseCode = "200", description = "El producto")
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese código",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ProductoResponse obtenerPorCodigo(@PathVariable String codigo) {
        return servicio.obtenerPorCodigo(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un producto", description = "Solo ADMINISTRADOR.")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o está vencido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "El rol del token no es ADMINISTRADOR",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto", description = "Solo ADMINISTRADOR.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o está vencido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "El rol del token no es ADMINISTRADOR",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un producto",
            description = "Solo ADMINISTRADOR. No se puede eliminar un producto que aparece en pedidos.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "401", description = "Falta el token o está vencido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "El rol del token no es ADMINISTRADOR",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "El producto aparece en pedidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
