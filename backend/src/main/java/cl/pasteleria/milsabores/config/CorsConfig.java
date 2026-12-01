package cl.pasteleria.milsabores.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Permite que el frontend React (otro puerto) llame a la API desde el navegador. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    // Se lee de application.properties (app.cors.origins). Admite varios separados por coma.
    @Value("${app.cors.origins}")
    private String[] origenesPermitidos;

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOrigins(origenesPermitidos)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
