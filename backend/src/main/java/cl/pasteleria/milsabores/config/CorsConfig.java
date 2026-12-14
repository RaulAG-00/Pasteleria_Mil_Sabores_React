package cl.pasteleria.milsabores.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Permite que el frontend React (otro puerto) llame a la API desde el navegador.
 *
 * Con Spring Security el CORS debe resolverse DENTRO del filtro de seguridad: la petición previa
 * "OPTIONS" del navegador no lleva el token y, si no se respondiera aquí, sería rechazada.
 * Por eso la configuración se expone como un bean CorsConfigurationSource (lo usa SecurityConfig).
 */
@Configuration
public class CorsConfig {

    // Se lee de application.properties (app.cors.origins). Admite varios separados por coma.
    @Value("${app.cors.origins}")
    private String[] origenesPermitidos;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(Arrays.asList(origenesPermitidos));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Incluye "Authorization", la cabecera donde viaja el token.
        configuracion.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", configuracion);
        return fuente;
    }
}
