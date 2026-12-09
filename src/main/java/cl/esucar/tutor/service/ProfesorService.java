package cl.esucar.tutor.service;

import cl.esucar.tutor.model.Coincidencia;
import cl.esucar.tutor.model.Profesor;
import org.springframework.stereotype.Service;
import cl.esucar.tutor.dto.PerfilProfesorRequest;
import cl.esucar.tutor.dto.UsuarioResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ProfesorService {

    private final List<String> temas = List.of(
            "Violencia intrafamiliar",
            "Legislación",
            "Seguridad comunitaria",
            "Investigación policial"
    );

    private final List<Profesor> profesores = new ArrayList<>();

    public List<String> obtenerTemas() {
        return temas;
    }

    public synchronized List<Profesor> obtenerProfesores() {
        return List.copyOf(profesores);
    }

    public boolean esTemaValido(String tema) {
        if (tema == null || tema.isBlank()) {
            return false;
        }

        for (String temaDisponible : temas) {
            if (temaDisponible.equalsIgnoreCase(tema.trim())) {
                return true;
            }
        }

        return false;
    }

    public synchronized List<Coincidencia> buscarCoincidencias(
            String tema,
            List<Long> excluidos
    ) {
        List<Coincidencia> resultados = new ArrayList<>();

        for (Profesor profesor : profesores) {

            if (profesor.getCuposDisponibles() <= 0) {
                continue;
            }

            if (excluidos.contains(profesor.getId())) {
                continue;
            }

            int puntaje;
            String motivo;

            if (tema.trim().equalsIgnoreCase(
                    profesor.getEspecialidadPrincipal()
            )) {
                puntaje = 100;
                motivo = "Coincide con su especialidad principal";

            } else if (tema.trim().equalsIgnoreCase(
                    profesor.getEspecialidadSecundaria()
            )) {
                puntaje = 75;
                motivo = "Coincide con su especialidad secundaria";

            } else if (tema.trim().equalsIgnoreCase(
                    profesor.getEspecialidadTerciaria()
            )) {
                puntaje = 50;
                motivo = "Coincide con su especialidad terciaria";

            } else {
                puntaje = 25;
                motivo = "Disponible como apoyo general";
            }

            resultados.add(
                    new Coincidencia(profesor, puntaje, motivo)
            );
        }

        resultados.sort(
                Comparator.comparingInt(
                        Coincidencia::getPuntaje
                ).reversed()
        );

        return resultados;
    }

    public synchronized Profesor guardarPerfil(
            UsuarioResponse usuario,
            PerfilProfesorRequest perfil
    ) {
        String principal = perfil.getEspecialidadPrincipal().trim();
        String secundaria = perfil.getEspecialidadSecundaria().trim();
        String terciaria = perfil.getEspecialidadTerciaria().trim();

        if (!esTemaValido(principal)
                || !esTemaValido(secundaria)
                || !esTemaValido(terciaria)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecciona especialidades de la lista de temas"
            );
        }

        if (principal.equalsIgnoreCase(secundaria)
                || principal.equalsIgnoreCase(terciaria)
                || secundaria.equalsIgnoreCase(terciaria)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las tres especialidades deben ser diferentes"
            );
        }

        Profesor profesor = new Profesor(
                usuario.getId(),
                usuario.getNombre(),
                principal,
                secundaria,
                terciaria,
                perfil.getCuposDisponibles()
        );

        profesores.removeIf(
                existente -> existente.getId().equals(usuario.getId())
        );
        profesores.add(profesor);

        return profesor;
    }
}
