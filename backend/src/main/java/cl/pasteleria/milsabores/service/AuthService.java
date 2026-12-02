package cl.pasteleria.milsabores.service;

import cl.pasteleria.milsabores.dto.ClienteResponse;
import cl.pasteleria.milsabores.dto.LoginRequest;
import cl.pasteleria.milsabores.exception.CredencialesInvalidasException;
import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String MENSAJE = "Correo o contraseña incorrectos.";

    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;

    public AuthService(ClienteRepository clientes, PasswordEncoder encoder) {
        this.clientes = clientes;
        this.encoder = encoder;
    }

    /**
     * Comprueba el correo y la contraseña (comparando contra el hash BCrypt) y devuelve los
     * datos del cliente. Para no dar pistas, el mensaje es el mismo si falla el correo o la clave.
     */
    @Transactional(readOnly = true)
    public ClienteResponse login(LoginRequest datos) {
        Cliente cliente = clientes.findByCorreo(datos.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE));

        if (!encoder.matches(datos.password(), cliente.getPassword())) {
            throw new CredencialesInvalidasException(MENSAJE);
        }
        return ClienteResponse.from(cliente);
    }
}
