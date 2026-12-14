package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.TipoUsuario;
import cl.pasteleria.milsabores.validation.RunValido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Datos que se reciben para crear o editar un cliente. */
public record ClienteRequest(
        @Schema(description = "RUN chileno con dígito verificador", example = "12.345.678-5")
        @NotBlank(message = "El RUN es obligatorio.")
        @RunValido
        String run,

        @Schema(example = "Nora")
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
        String nombre,

        @Schema(example = "Prueba")
        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
        String apellidos,

        @Schema(description = "Solo @duoc.cl, @profesor.duoc.cl o @gmail.com", example = "nora@gmail.com")
        @NotBlank(message = "El correo es obligatorio.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(regexp = "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Solo se permiten correos @duoc.cl, @profesor.duoc.cl y @gmail.com.")
        String correo,

        @Schema(example = "1995-04-10")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
        LocalDate fechaNacimiento,

        /** Si no se envía, se asume CLIENTE. */
        @Schema(description = "Si no se envía, se asume CLIENTE. En /api/auth/registro se ignora y siempre es CLIENTE.",
                example = "CLIENTE")
        TipoUsuario tipoUsuario,

        @Schema(example = "Valparaíso")
        @NotBlank(message = "La región es obligatoria.")
        @Size(max = 100)
        String region,

        @Schema(example = "Quilpué")
        @NotBlank(message = "La comuna es obligatoria.")
        @Size(max = 100)
        String comuna,

        @Schema(example = "Calle 1 #123")
        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres.")
        String direccion,

        /** Obligatoria al crear. Al editar, si no se envía se conserva la anterior. */
        @Schema(description = "4 a 10 caracteres. Se guarda cifrada y nunca se devuelve.", example = "abcd")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres.")
        String password
) {
}
