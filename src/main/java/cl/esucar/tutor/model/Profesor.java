package cl.esucar.tutor.model;

public class Profesor {

    private Long id;
    private String nombre;
    private String especialidadPrincipal;
    private String especialidadSecundaria;
    private String especialidadTerciaria;
    private int cuposDisponibles;

    public Profesor(
            Long id,
            String nombre,
            String especialidadPrincipal,
            String especialidadSecundaria,
            String especialidadTerciaria,
            int cuposDisponibles
    ) {
        this.id = id;
        this.nombre = nombre;
        this.especialidadPrincipal = especialidadPrincipal;
        this.especialidadSecundaria = especialidadSecundaria;
        this.especialidadTerciaria = especialidadTerciaria;
        this.cuposDisponibles = cuposDisponibles;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEspecialidadPrincipal() {
        return especialidadPrincipal;
    }

    public String getEspecialidadSecundaria() {
        return especialidadSecundaria;
    }

    public String getEspecialidadTerciaria() {
        return especialidadTerciaria;
    }

    public int getCuposDisponibles() {
        return cuposDisponibles;
    }
}