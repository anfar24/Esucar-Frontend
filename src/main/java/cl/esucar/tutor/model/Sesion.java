package cl.esucar.tutor.model;

import java.time.Instant;

public class Sesion {
    private final String correo;
    private final Instant venceEn;


    public Sesion(String correo, Instant venceEn) {
        this.correo = correo;
        this.venceEn = venceEn;
    }
    public String getCorreo() {
        return correo;
    }

    public Instant getVenceEn() {
        return venceEn;
    }
}
