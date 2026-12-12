package cl.esucar.tutor.model;

import cl.esucar.tutor.dto.AsignacionResponse;
import jakarta.persistence.*;

@Entity
@Table(name = "asignaciones")
public class Asignacion {
    @Id
    @Column(name = "alumno_id")
    private Long alumnoId;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "alumno_id")
    private Usuario alumno;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profesor_id")
    private PerfilProfesor profesor;

    @Column(nullable = false, length = 100)
    private String tema;

    protected Asignacion() { }

    public Asignacion(Usuario alumno, PerfilProfesor profesor, String tema) {
        this.alumnoId = alumno.getId();
        this.alumno = alumno;
        this.profesor = profesor;
        this.tema = tema;
    }

    public AsignacionResponse comoRespuesta() {
        Profesor datos = profesor.comoRespuesta();
        return new AsignacionResponse(alumnoId, datos.getId(), datos.getNombre(), tema);
    }
}
