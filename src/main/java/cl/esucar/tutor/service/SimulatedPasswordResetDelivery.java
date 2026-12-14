package cl.esucar.tutor.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/** Exclusivo para cuentas ficticias y demostraciones. No envía correos. */
@Service
@ConditionalOnProperty(name = "app.password-reset.delivery", havingValue = "simulation", matchIfMissing = true)
public class SimulatedPasswordResetDelivery implements PasswordResetDelivery {
    @Override public void comprobarConfiguracion() { }
    @Override public boolean enviar(String correo, String token) { return true; }
    @Override public boolean simulacion() { return true; }
}
