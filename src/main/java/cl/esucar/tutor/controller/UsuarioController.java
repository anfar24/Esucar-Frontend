package cl.esucar.tutor.controller;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/mi-perfil")
public class UsuarioController {
    private final AuthService auth;
    public UsuarioController(AuthService auth) { this.auth = auth; }

    @GetMapping
    public UsuarioResponse consultar(
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        return auth.obtenerUsuario(autorizacion);
    }

    @PutMapping
    public UsuarioResponse editar(
            @RequestHeader(value = "Authorization", required = false) String autorizacion,
            @Valid @RequestBody EditarPerfilRequest datos) {
        return auth.editarPerfil(autorizacion, datos);
    }
}
