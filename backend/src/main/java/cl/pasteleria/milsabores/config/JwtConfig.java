package cl.pasteleria.milsabores.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Piezas necesarias para trabajar con JWT: la clave secreta, quien FIRMA los tokens (encoder),
 * quien los VALIDA en cada petición (decoder) y cómo se convierte el claim "rol" en permisos.
 *
 * Los tokens se firman con HMAC-SHA256 (HS256) usando la clave de app.jwt.secret.
 */
@Configuration
public class JwtConfig {

    /** HS256 exige una clave de al menos 256 bits (32 bytes). */
    private static final int LARGO_MINIMO_CLAVE = 32;

    /** Nombre del claim donde se guarda el tipo de usuario (ADMINISTRADOR, CLIENTE, VENDEDOR). */
    public static final String CLAIM_ROL = "rol";

    /** Nombre del claim donde se guarda el id del cliente. */
    public static final String CLAIM_ID = "uid";

    @Bean
    public SecretKey claveJwt(@Value("${app.jwt.secret}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < LARGO_MINIMO_CLAVE) {
            throw new IllegalStateException(
                    "app.jwt.secret debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    /** Firma los tokens que entrega el login. */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    /** Verifica la firma, la fecha de expiración y el emisor de cada token recibido. */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveJwt, @Value("${app.jwt.emisor}") String emisor) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(claveJwt)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        // El validador por defecto revisa la fecha de expiración; con "WithIssuer" también el emisor.
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(emisor));
        return decoder;
    }

    /** Convierte el claim "rol" en una autoridad de Spring: "ADMINISTRADOR" -> ROLE_ADMINISTRADOR. */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName(CLAIM_ROL);
        autoridades.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }
}
