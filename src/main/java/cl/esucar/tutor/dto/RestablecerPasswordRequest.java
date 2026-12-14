package cl.esucar.tutor.dto;

import jakarta.validation.constraints.*;

public record RestablecerPasswordRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}",
                message = "El código de recuperación no tiene un formato válido") String token,
        @NotBlank @Size(min = 8, max = 64,
                message = "La contraseña debe tener entre 8 y 64 caracteres") String passwordNueva
) { }
