package cl.esucar.tutor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.server.ResponseStatusException;

@Service
@ConditionalOnProperty(name = "app.password-reset.delivery", havingValue = "smtp")
public class SmtpPasswordResetDelivery implements PasswordResetDelivery {
    private static final Logger log = LoggerFactory.getLogger(SmtpPasswordResetDelivery.class);
    private final JavaMailSender sender;
    private final boolean enabled;
    private final String from;

    public SmtpPasswordResetDelivery(JavaMailSender sender,
            @Value("${app.password-reset.mail-enabled:false}") boolean enabled,
            @Value("${app.password-reset.from:}") String from) {
        this.sender = sender;
        this.enabled = enabled;
        this.from = from;
    }

    @Override
    public void comprobarConfiguracion() {
        if (!enabled || from.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La recuperación por correo todavía no está configurada");
        }
    }

    @Override
    public boolean enviar(String correo, String token) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(from);
        mensaje.setTo(correo);
        mensaje.setSubject("ESUCAR - Recuperar contraseña");
        mensaje.setText("Solicitaste recuperar tu contraseña de ESUCAR.\n\n"
                + "Copia este código en la app:\n" + token
                + "\n\nVence en 15 minutos y solo puede usarse una vez."
                + " Si no lo solicitaste, ignora este correo.");
        try {
            sender.send(mensaje);
            return true;
        } catch (MailException e) {
            // No registrar destinatario, código ni credenciales SMTP.
            log.warn("No se pudo entregar un correo de recuperación. Revisar SMTP.");
            return false;
        }
    }
}
