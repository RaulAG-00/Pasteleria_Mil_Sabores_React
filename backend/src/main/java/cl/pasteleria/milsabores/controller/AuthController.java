package cl.pasteleria.milsabores.controller;

import cl.pasteleria.milsabores.dto.ClienteResponse;
import cl.pasteleria.milsabores.dto.LoginRequest;
import cl.pasteleria.milsabores.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    // POST /api/auth/login  con { "correo": "...", "password": "..." }
    @PostMapping("/login")
    public ClienteResponse login(@Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }
}
