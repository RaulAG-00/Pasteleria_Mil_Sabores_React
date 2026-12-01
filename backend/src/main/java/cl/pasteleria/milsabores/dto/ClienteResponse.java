package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.model.TipoUsuario;
import java.time.LocalDate;

/** Datos que se devuelven de un cliente. Nunca incluye la contraseña. */
public record ClienteResponse(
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
    public static ClienteResponse from(Cliente c) {
        return new ClienteResponse(c.getId(), c.getRun(), c.getNombre(), c.getApellidos(),
                c.getCorreo(), c.getFechaNacimiento(), c.getTipoUsuario(), c.getRegion(),
                c.getComuna(), c.getDireccion());
    }
}
