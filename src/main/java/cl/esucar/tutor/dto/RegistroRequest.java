package cl.esucar.tutor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistroRequest {

    @NotBlank(message= "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message= "El correo no tiene un formato valido")
    @Pattern(
            regexp = "(?i)^[^@\\s]+@(alumno|profesor)\\.esucar\\.cl$",
            message = "Usa un correo @alumno.esucar.cl o @profesor.esucar.cl"

    )
    @Size(max = 250)
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(

            min= 8,
            max= 64,
            message = "La contraseña debe tener entre 8 y 64 Caracteres "
    )
    private String password;
    public RegistroRequest() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
}
