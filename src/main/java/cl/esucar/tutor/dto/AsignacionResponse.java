package cl.esucar.tutor.dto;

public record AsignacionResponse(
        Long alumnoId,
        Long profesorId,
        String nombreProfesor,
        String tema
) {
}
