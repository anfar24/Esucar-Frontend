package cl.esucar.tutor.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class SmtpPasswordResetDeliveryTests {
    @Test void rechazaEnvioDesactivadoOSinRemitente() {
        var sender=mock(JavaMailSender.class);
        assertThrows(ResponseStatusException.class,
                () -> new SmtpPasswordResetDelivery(sender,false,"remitente@example.com").comprobarConfiguracion());
        assertThrows(ResponseStatusException.class,
                () -> new SmtpPasswordResetDelivery(sender,true,"").comprobarConfiguracion());
    }
    @Test void enviaCodigoYVencimientoSinPassword() {
        var sender=mock(JavaMailSender.class);
        var servicio=new SmtpPasswordResetDelivery(sender,true,"remitente@example.com");
        servicio.comprobarConfiguracion();
        assertTrue(servicio.enviar("alumno@example.com","codigo-temporal"));
        var captor=ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        assertEquals("alumno@example.com",captor.getValue().getTo()[0]);
        assertTrue(captor.getValue().getText().contains("codigo-temporal"));
        assertTrue(captor.getValue().getText().contains("15 minutos"));
    }
    @Test void falloSmtpNoPropagaCredencialesNiExcepcion() {
        var sender=mock(JavaMailSender.class);
        doThrow(new MailSendException("fallo simulado")).when(sender).send(any(SimpleMailMessage.class));
        assertFalse(new SmtpPasswordResetDelivery(sender,true,"remitente@example.com")
                .enviar("alumno@example.com","codigo-temporal"));
    }
}
