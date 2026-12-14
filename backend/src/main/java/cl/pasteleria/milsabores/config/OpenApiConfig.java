package cl.pasteleria.milsabores.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Información general que se muestra en Swagger UI (http://localhost:8080/swagger-ui.html).
 * El JSON de la especificación OpenAPI queda en http://localhost:8080/v3/api-docs.
 *
 * Declara también el esquema de seguridad "bearerAuth": agrega el botón "Authorize" para pegar
 * el token JWT y que Swagger lo envíe en la cabecera Authorization de cada prueba.
 */
@Configuration
public class OpenApiConfig {

    /** Nombre con el que se identifica el esquema de seguridad dentro de la especificación. */
    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Pastelería Mil Sabores")
                        .version("1.0.0")
                        .description("""
                                API REST para gestionar clientes, productos y pedidos de la pastelería.

                                **Cómo probar los endpoints protegidos:**
                                1. Ejecuta `POST /api/auth/login` con una cuenta de prueba.
                                2. Copia el valor del campo `token` de la respuesta.
                                3. Pulsa el botón **Authorize**, pega el token (sin la palabra "Bearer") y confirma.
                                """)
                        .contact(new Contact().name("Equipo Mil Sabores")))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtenido en /api/auth/login")))
                // Por defecto todos los endpoints piden el token; los públicos lo desactivan
                // con @SecurityRequirements() en su método.
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
