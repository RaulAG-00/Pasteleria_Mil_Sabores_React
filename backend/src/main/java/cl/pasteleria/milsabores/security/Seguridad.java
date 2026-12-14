package cl.pasteleria.milsabores.security;

import cl.pasteleria.milsabores.config.JwtConfig;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Ayudas para saber QUIÉN hace la petición (según su token) y decidir si puede ver o modificar
 * un dato. Se usa desde los controladores y desde @PreAuthorize (con el nombre "seguridad").
 */
@Component("seguridad")
public class Seguridad {

    private static final String ADMIN = "ROLE_ADMINISTRADOR";
    private static final String VENDEDOR = "ROLE_VENDEDOR";

    /** Id del cliente dueño del token (claim "uid"), o null si no hay un token JWT. */
    public Long idDe(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            Object valor = jwt.getClaim(JwtConfig.CLAIM_ID);
            if (valor instanceof Number numero) {
                return numero.longValue();
            }
            if (valor != null) {
                return Long.valueOf(valor.toString());
            }
        }
        return null;
    }

    /** Igual que idDe, pero lanza 403 si el token no trae id (nunca se debe seguir sin saber quién es). */
    public Long idObligatorio(Authentication auth) {
        Long id = idDe(auth);
        if (id == null) {
            throw new AccessDeniedException("El token no identifica a ningún cliente.");
        }
        return id;
    }

    public boolean esAdministrador(Authentication auth) {
        return tieneAutoridad(auth, ADMIN);
    }

    /** Administrador o vendedor: pueden ver todos los pedidos y cambiar su estado. */
    public boolean esPersonal(Authentication auth) {
        return tieneAutoridad(auth, ADMIN) || tieneAutoridad(auth, VENDEDOR);
    }

    /** true si el token pertenece al cliente con ese id. */
    public boolean esElMismo(Authentication auth, Long clienteId) {
        Long propio = idDe(auth);
        return propio != null && propio.equals(clienteId);
    }

    /** Lanza 403 si la persona no es el cliente indicado ni parte del personal. */
    public void exigirPropietarioOPersonal(Authentication auth, Long clienteId) {
        if (!esPersonal(auth) && !esElMismo(auth, clienteId)) {
            throw new AccessDeniedException("No tienes permisos para acceder a datos de otro cliente.");
        }
    }

    private boolean tieneAutoridad(Authentication auth, String autoridad) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> autoridad.equals(a.getAuthority()));
    }
}
