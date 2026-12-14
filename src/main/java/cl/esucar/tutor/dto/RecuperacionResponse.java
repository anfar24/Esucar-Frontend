package cl.esucar.tutor.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecuperacionResponse(String mensaje, String codigoSimulado, Instant venceEn) {
    public static RecuperacionResponse generica(String mensaje) {
        return new RecuperacionResponse(mensaje, null, null);
    }
}
