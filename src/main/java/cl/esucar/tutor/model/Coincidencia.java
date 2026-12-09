package cl.esucar.tutor.model;

public class Coincidencia {

    private Profesor profesor;
    private int puntaje;
    private String motivo;

    public Coincidencia(
            Profesor profesor,
            int puntaje,
            String motivo
    ) {
        this.profesor = profesor;
        this.puntaje = puntaje;
        this.motivo = motivo;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getMotivo() {
        return motivo;
    }
}