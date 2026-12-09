package cl.esucar.tutor.dto;
import cl.esucar.tutor.model.Rol;



public class UsuarioResponse {

    private final Long id;
    private final String nombre;
    private final String correo;
    private final Rol rol;
    public UsuarioResponse(Long id, String nombre, String correo, Rol rol) {

        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }
    public Long getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getCorreo() {
        return correo;
    }
    public Rol getRol() {
        return rol;
    }
}