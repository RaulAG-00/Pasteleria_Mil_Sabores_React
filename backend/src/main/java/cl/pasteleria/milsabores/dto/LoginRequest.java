package cl.pasteleria.milsabores.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Datos que se reciben para iniciar sesión. */
public record LoginRequest(
        @Schema(description = "Correo con el que se registró el cliente", example = "admin@gmail.com")
        @NotBlank(message = "El correo es obligatorio.")
        String correo,

        @Schema(description = "Contraseña (4 a 10 caracteres)", example = "admin1")
        @NotBlank(message = "La contraseña es obligatoria.")
        String password
) {
}
