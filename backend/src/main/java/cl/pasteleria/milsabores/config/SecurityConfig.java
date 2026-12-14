package cl.pasteleria.milsabores.config;

import cl.pasteleria.milsabores.security.ManejadorErroresSeguridad;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Cadena de seguridad de la API: sin sesiones (STATELESS) y con autenticación por token JWT
 * enviado en la cabecera "Authorization: Bearer <token>".
 *
 * Reglas (de arriba hacia abajo; gana la primera que coincide):
 *  - Públicos: login, registro, catálogo de productos (solo lectura), Swagger y consola H2.
 *  - Productos: crear, editar y eliminar solo el ADMINISTRADOR.
 *  - Clientes y pedidos: exigen token; el detalle fino (admin / dueño del dato) se valida con
 *    @PreAuthorize y en los controladores, porque depende de QUIÉN es el dato.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Los patrones se construyen explícitamente como "path patterns" de Spring MVC. Así no hay
    // ambigüedad con la consola de H2, que es un servlet aparte.
    private static final PathPatternRequestMatcher.Builder RUTAS = PathPatternRequestMatcher.withDefaults();

    private static RequestMatcher ruta(String patron) {
        return RUTAS.matcher(patron);
    }

    private static RequestMatcher ruta(HttpMethod metodo, String patron) {
        return RUTAS.matcher(metodo, patron);
    }

    @Bean
    public SecurityFilterChain filtroDeSeguridad(HttpSecurity http,
                                                 JwtAuthenticationConverter convertidorJwt,
                                                 ManejadorErroresSeguridad manejadorErrores) throws Exception {
        http
                // La API no usa cookies de sesión, por eso no hace falta protección CSRF.
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // La consola de H2 se muestra dentro de un <frame>: hay que permitirlo.
                .headers(cabeceras -> cabeceras.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(rutas -> rutas
                        // --- Públicas ---
                        .requestMatchers(ruta(HttpMethod.OPTIONS, "/**")).permitAll()
                        .requestMatchers(ruta(HttpMethod.POST, "/api/auth/login")).permitAll()
                        .requestMatchers(ruta(HttpMethod.POST, "/api/auth/registro")).permitAll()
                        .requestMatchers(ruta(HttpMethod.GET, "/api/productos/**")).permitAll()
                        .requestMatchers(ruta("/v3/api-docs/**"), ruta("/swagger-ui/**"),
                                ruta("/swagger-ui.html")).permitAll()
                        .requestMatchers(ruta("/h2-console/**")).permitAll()
                        // --- Solo administrador ---
                        .requestMatchers(ruta("/api/productos/**")).hasRole("ADMINISTRADOR")
                        // --- Cualquier otra ruta (clientes, pedidos...) exige token ---
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorJwt))
                        .authenticationEntryPoint(manejadorErrores)
                        .accessDeniedHandler(manejadorErrores))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(manejadorErrores)
                        .accessDeniedHandler(manejadorErrores));
        return http.build();
    }
}
