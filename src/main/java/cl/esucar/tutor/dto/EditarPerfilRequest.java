package cl.esucar.tutor.dto;

import jakarta.validation.constraints.*;

public record EditarPerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres") String nombre,
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 250)
        @Pattern(regexp = "(?i)^[^@\\s]+@(alumno|profesor)\\.esucar\\.cl$",
                message = "Usa un correo institucional permitido") String correo
) { }
