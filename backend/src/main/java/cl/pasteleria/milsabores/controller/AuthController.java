package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.AuthResponse;
import cl.pasteleria.milsabores.dto.ClienteRequest;
import cl.pasteleria.milsabores.dto.LoginRequest;
import cl.pasteleria.milsabores.exception.ApiError;
import cl.pasteleria.milsabores.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión y registro. Entregan el token JWT.")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    // POST /api/auth/login  con { "correo": "...", "password": "..." }
    // Devuelve el token JWT (campo "token") y los datos del cliente.
    @PostMapping("/login")
    @SecurityRequirements // público: no pide token
    @Operation(summary = "Iniciar sesión",
            description = "Comprueba el correo y la contraseña y devuelve un token JWT. "
                    + "Ese token se envía después en la cabecera `Authorization: Bearer <token>`.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada: devuelve el token y los datos del cliente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }

    // POST /api/auth/registro  con los mismos datos que crear un cliente.
    // Crea la cuenta como CLIENTE y deja la sesión iniciada (devuelve el token).
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements // público: no pide token
    @Operation(summary = "Registrarse como cliente",
            description = "Crea una cuenta de tipo CLIENTE (aunque se envíe otro tipo) y devuelve "
                    + "el token, igual que el login.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada: devuelve el token y los datos del cliente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un cliente con ese correo o RUN",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public AuthResponse registro(@Valid @RequestBody ClienteRequest datos) {
        return servicio.registrar(datos);
    }
}
