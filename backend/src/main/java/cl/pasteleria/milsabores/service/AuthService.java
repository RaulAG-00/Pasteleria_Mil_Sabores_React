package cl.pasteleria.milsabores.service;

import cl.pasteleria.milsabores.dto.AuthResponse;
import cl.pasteleria.milsabores.dto.ClienteRequest;
import cl.pasteleria.milsabores.dto.ClienteResponse;
import cl.pasteleria.milsabores.dto.LoginRequest;
import cl.pasteleria.milsabores.exception.CredencialesInvalidasException;
import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.model.TipoUsuario;
import cl.pasteleria.milsabores.repository.ClienteRepository;
import cl.pasteleria.milsabores.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String MENSAJE = "Correo o contraseña incorrectos.";

    private final ClienteRepository clientes;
    private final ClienteService clienteService;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(ClienteRepository clientes, ClienteService clienteService,
                       PasswordEncoder encoder, JwtService jwt) {
        this.clientes = clientes;
        this.clienteService = clienteService;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /**
     * Comprueba el correo y la contraseña (comparando contra el hash BCrypt) y devuelve el token
     * JWT junto con los datos del cliente. Para no dar pistas, el mensaje es el mismo si falla
     * el correo o la clave.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest datos) {
        Cliente cliente = clientes.findByCorreo(datos.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE));

        if (!encoder.matches(datos.password(), cliente.getPassword())) {
            throw new CredencialesInvalidasException(MENSAJE);
        }
        return conToken(ClienteResponse.from(cliente));
    }

    /**
     * Registro público. Sea lo que sea que venga en el JSON, la cuenta se crea SIEMPRE como
     * CLIENTE: así nadie puede registrarse a sí mismo como administrador.
     */
    @Transactional
    public AuthResponse registrar(ClienteRequest datos) {
        ClienteRequest comoCliente = new ClienteRequest(datos.run(), datos.nombre(), datos.apellidos(),
                datos.correo(), datos.fechaNacimiento(), TipoUsuario.CLIENTE, datos.region(),
                datos.comuna(), datos.direccion(), datos.password());
        return conToken(clienteService.crear(comoCliente));
    }

    private AuthResponse conToken(ClienteResponse cliente) {
        JwtService.TokenEmitido emitido = jwt.emitir(cliente);
        return AuthResponse.of(emitido.token(), emitido.expiraEnSegundos(), cliente);
    }
}
