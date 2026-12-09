package cl.esucar.tutor.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadoController {

    @GetMapping("/api/estado")
    public String obtenerEstado() {
        return "Backend ESUCAR funcionando";
    }
}