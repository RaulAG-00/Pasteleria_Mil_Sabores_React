package cl.pasteleria.milsabores.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error de la API. `errores` trae el detalle por campo en las validaciones. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String mensaje,
        Map<String, String> errores
) {
}
