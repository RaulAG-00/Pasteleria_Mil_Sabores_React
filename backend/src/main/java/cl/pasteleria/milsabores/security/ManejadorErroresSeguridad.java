package cl.pasteleria.milsabores.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Las respuestas 401 y 403 las genera el filtro de seguridad, antes de llegar a los controladores,
 * así que el GlobalExceptionHandler no las ve. Esta clase las escribe con el MISMO formato JSON
 * (ApiError) que usan todos los demás errores de la API.
 */
@Component
public class ManejadorErroresSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    /** Falta el token, está vencido o es inválido -> 401. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        escribir(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Debes iniciar sesión para acceder a este recurso.");
    }

    /** El token es válido pero el rol no alcanza -> 403. */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        escribir(response, HttpServletResponse.SC_FORBIDDEN,
                "No tienes permisos para realizar esta acción.");
    }

    // Los mensajes son fijos (sin comillas), por eso se puede armar el JSON a mano.
    private void escribir(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\","
                + "\"status\":" + estado + ","
                + "\"mensaje\":\"" + mensaje + "\","
                + "\"errores\":{}}");
    }
}
