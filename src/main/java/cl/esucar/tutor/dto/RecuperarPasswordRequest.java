package cl.esucar.tutor.dto;

import jakarta.validation.constraints.*;

public record RecuperarPasswordRequest(
        @NotBlank @Email @Size(max = 250)
        @Pattern(regexp = "(?i)^[^@\\s]+@(alumno|profesor)\\.esucar\\.cl$",
                message = "Usa un correo institucional permitido") String correo
) { }
