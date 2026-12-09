package cl.esucar.tutor.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PerfilProfesorRequest {

    @NotBlank (message= "La especialidad principal es obligatoria")
    private String especialidadPrincipal;

    @NotBlank(message = "La especialidad secundaria es obligatoria")
    private String especialidadSecundaria;

    @NotBlank(message= "La especialidad terciaria es obligatoria ")
    private String especialidadTerciaria;

    @Min(value= 0, message= "Los cupos no pueden ser negativos")
    private int cuposDisponibles;

    public PerfilProfesorRequest() {

    }
    public String getEspecialidadPrincipal() {
        return especialidadPrincipal;
    }
    public void setEspecialidadPrincipal(String especialidadPrincipal) {
        this.especialidadPrincipal = especialidadPrincipal;
    }

    public String getEspecialidadSecundaria() {
        return especialidadSecundaria;
    }
    public void setEspecialidadSecundaria(String especialidadSecundaria) {
        this.especialidadSecundaria = especialidadSecundaria;
    }
    public String getEspecialidadTerciaria() {
        return especialidadTerciaria;
    }

    public void setEspecialidadTerciaria(String especialidadTerciaria){
        this.especialidadTerciaria = especialidadTerciaria;
    }

    public int getCuposDisponibles(){
    return cuposDisponibles;
    }
    public void setCuposDisponibles(int cuposDisponibles){
        this.cuposDisponibles = cuposDisponibles;
    }


}
