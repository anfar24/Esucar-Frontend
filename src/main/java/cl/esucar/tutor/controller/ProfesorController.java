package cl.esucar.tutor.controller;

import cl.esucar.tutor.model.Coincidencia;
import cl.esucar.tutor.model.Profesor;
import cl.esucar.tutor.service.ProfesorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProfesorController {

    private final ProfesorService profesorService;

    public ProfesorController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @GetMapping("/temas")
    public List<String> obtenerTemas() {
        return profesorService.obtenerTemas();
    }

    @GetMapping("/profesores")
    public List<Profesor> obtenerProfesores() {
        return profesorService.obtenerProfesores();
    }

    @GetMapping("/coincidencias")
    public List<Coincidencia> buscarCoincidencias(
            @RequestParam String tema,
            @RequestParam(required = false) List<Long> excluidos
    ) {
        if (!profesorService.esTemaValido(tema)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecciona un tema válido de /api/temas"
            );
        }

        List<Long> idsExcluidos;

        if (excluidos == null) {
            idsExcluidos = List.of();
        } else {
            idsExcluidos = excluidos;
        }

        return profesorService.buscarCoincidencias(
                tema,
                idsExcluidos
        );
    }
}
