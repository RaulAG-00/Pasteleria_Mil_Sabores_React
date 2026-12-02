package cl.pasteleria.milsabores.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos que se reciben para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio.")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria.")
        String password
) {
}
