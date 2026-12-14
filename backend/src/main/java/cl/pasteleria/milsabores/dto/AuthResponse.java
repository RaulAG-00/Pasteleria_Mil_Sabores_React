package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.TipoUsuario;
import java.time.LocalDate;

/**
 * Respuesta de login y registro: el token JWT más los datos del cliente (sin contraseña).
 *
 * Los datos del cliente van al mismo nivel que el token (no dentro de un sub-objeto) para que
 * la respuesta siga siendo compatible con el frontend actual, que ya lee esos campos.
 */
public record AuthResponse(
        String token,
        String tipoToken,
        long expiraEnSegundos,
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        TipoUsuario tipoUsuario,
        String region,
        String comuna,
        String direccion
) {
    public static AuthResponse of(String token, long expiraEnSegundos, ClienteResponse c) {
        return new AuthResponse(token, "Bearer", expiraEnSegundos, c.id(), c.run(), c.nombre(),
                c.apellidos(), c.correo(), c.fechaNacimiento(), c.tipoUsuario(), c.region(),
                c.comuna(), c.direccion());
    }
}
