package cl.esucar.tutor.controller;

import cl.esucar.tutor.dto.RegistroRequest;
import cl.esucar.tutor.dto.UsuarioResponse;
import cl.esucar.tutor.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import cl.esucar.tutor.dto.LoginRequest;

import cl.esucar.tutor.dto.LoginResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(
            @Valid @RequestBody RegistroRequest registro
    ) {
        return authService.registrar(registro);
    }
    @PostMapping("/login")
    public LoginResponse iniciarSesion(
            @Valid @RequestBody LoginRequest login
    ) {
        return authService.iniciarSesion(login);
    }
    @GetMapping("/yo")
    public UsuarioResponse obtenerMiUsuario(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String autorizacion
    ) {
        return authService.obtenerUsuario(autorizacion);
    }
}