package cl.pasteleria.milsabores.security;

import cl.pasteleria.milsabores.config.JwtConfig;
import cl.pasteleria.milsabores.dto.ClienteResponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Crea los tokens JWT que se entregan al iniciar sesión o registrarse. */
@Service
public class JwtService {

    /** Token ya firmado y los segundos que dura (para que el frontend sepa cuándo vence). */
    public record TokenEmitido(String token, long expiraEnSegundos) {
    }

    private final JwtEncoder encoder;
    private final String emisor;
    private final Duration duracion;

    public JwtService(JwtEncoder encoder,
                      @Value("${app.jwt.emisor}") String emisor,
                      @Value("${app.jwt.expiracion-minutos}") long minutos) {
        this.encoder = encoder;
        this.emisor = emisor;
        this.duracion = Duration.ofMinutes(minutos);
    }

    /**
     * Genera un token para el cliente. Contiene: el correo (subject), su id (uid), su tipo (rol),
     * quién lo emitió, cuándo y hasta cuándo es válido. NUNCA incluye la contraseña.
     */
    public TokenEmitido emitir(ClienteResponse cliente) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))
                .subject(cliente.correo())
                .claim(JwtConfig.CLAIM_ID, cliente.id())
                .claim(JwtConfig.CLAIM_ROL, cliente.tipoUsuario().name())
                .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
        return new TokenEmitido(token, duracion.toSeconds());
    }
}
