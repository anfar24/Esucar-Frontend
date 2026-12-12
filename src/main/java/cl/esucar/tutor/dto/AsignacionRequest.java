package cl.esucar.tutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AsignacionRequest {
    @NotNull
    @Positive
    private Long profesorId;

    @NotBlank
    private String tema;

    public Long getProfesorId() { return profesorId; }
    public void setProfesorId(Long profesorId) { this.profesorId = profesorId; }
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }
}
