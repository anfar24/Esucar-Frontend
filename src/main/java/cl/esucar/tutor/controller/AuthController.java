package cl.esucar.tutor.controller;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.service.AuthService;
import cl.esucar.tutor.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final PasswordResetService recuperacion;

    public AuthController(AuthService auth, PasswordResetService recuperacion) {
        this.auth = auth;
        this.recuperacion = recuperacion;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return auth.iniciarSesion(datos);
    }

    @GetMapping("/yo")
    public UsuarioResponse yo(
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        return auth.obtenerUsuario(autorizacion);
    }

    @PutMapping("/password")
    public MensajeResponse cambiarPassword(
            @RequestHeader(value = "Authorization", required = false) String autorizacion,
            @Valid @RequestBody CambiarPasswordRequest datos) {
        return auth.cambiarPassword(autorizacion, datos);
    }

    @PostMapping("/recuperar-password")
    public RecuperacionResponse solicitar(@Valid @RequestBody RecuperarPasswordRequest datos) {
        return recuperacion.solicitar(datos);
    }

    @PostMapping("/restablecer-password")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerPasswordRequest datos) {
        return recuperacion.restablecer(datos);
    }

    @PostMapping("/logout")
    public MensajeResponse salir(
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        return auth.cerrarSesion(autorizacion);
    }
}
