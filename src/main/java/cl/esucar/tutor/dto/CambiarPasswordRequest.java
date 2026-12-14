package cl.esucar.tutor.dto;

import jakarta.validation.constraints.*;

public record CambiarPasswordRequest(
        @NotBlank(message = "La contraseña actual es obligatoria") String passwordActual,
        @NotBlank(message = "La contraseña nueva es obligatoria")
        @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
        String passwordNueva
) { }
