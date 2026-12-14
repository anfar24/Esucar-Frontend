package cl.esucar.tutor.service;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.model.*;
import cl.esucar.tutor.repository.UsuarioRepository;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class PasswordResetServiceTests {
    private final UsuarioRepository repo=mock(UsuarioRepository.class);
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(4);
    private final AuthService auth=mock(AuthService.class);
    private final PasswordResetDelivery correo=mock(PasswordResetDelivery.class);
    private final MutableClock clock=new MutableClock();
    private Usuario usuario;
    private PasswordResetService service;

    @BeforeEach void preparar() {
        usuario=new Usuario("Ana","ana@profesor.esucar.cl",encoder.encode("ClaveOriginal1"),Rol.PROFESOR);
        ReflectionTestUtils.setField(usuario,"id",1L);
        when(repo.findByCorreo("ana@profesor.esucar.cl")).thenReturn(Optional.of(usuario));
        when(repo.buscarParaActualizar(1L)).thenReturn(Optional.of(usuario));
        when(repo.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        when(correo.enviar(anyString(),anyString())).thenReturn(true);
        service=new PasswordResetService(repo,encoder,auth,correo,clock);
    }
    @Test void generaCodigoAleatorioDe43CaracteresYNoLoDevuelveEnRespuesta() {
        var respuesta=solicitar();String codigo=codigo();
        assertTrue(codigo.matches("[A-Za-z0-9_-]{43}"));
        assertFalse(respuesta.mensaje().contains(codigo));
        assertNull(respuesta.codigoSimulado());
    }
    @Test void correoInexistenteRecibeLaMismaRespuestaSinEnvio() {
        var conocido=solicitar();
        var desconocido=service.solicitar(new RecuperarPasswordRequest("nadie@alumno.esucar.cl"));
        assertEquals(conocido,desconocido);
        verify(correo,times(1)).enviar(anyString(),anyString());
    }
    @Test void normalizaCorreo() {
        service.solicitar(new RecuperarPasswordRequest(" ANA@PROFESOR.ESUCAR.CL "));
        verify(correo).enviar(eq("ana@profesor.esucar.cl"),anyString());
    }
    @Test void limitaReenvioDurante60Segundos() {
        solicitar();solicitar();
        verify(correo,times(1)).enviar(anyString(),anyString());
    }
    @Test void nuevoCodigoInvalidaElAnterior() {
        solicitar();String anterior=codigo();
        clock.avanzar(Duration.ofSeconds(61));solicitar();
        assertStatus(400,() -> restablecer(anterior));
        restablecer(codigo());
        assertTrue(encoder.matches("NuevaClave123",usuario.getPasswordHash()));
    }
    @Test void restableceHashRevocaSesionesYConsumeCodigo() {
        solicitar();String codigo=codigo();restablecer(codigo);
        assertTrue(encoder.matches("NuevaClave123",usuario.getPasswordHash()));
        verify(auth).invalidarSesiones(usuario.getCorreo());
        assertStatus(400,() -> restablecer(codigo));
    }
    @Test void codigoVenceExactamenteALos15Minutos() {
        solicitar();String codigo=codigo();clock.avanzar(Duration.ofMinutes(15));
        assertStatus(400,() -> restablecer(codigo));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void rechazaCodigoInventado() { assertStatus(400,() -> restablecer("x".repeat(43))); }
    @Test void noReutilizaPasswordActualYPermiteCorregirLaNueva() {
        solicitar();String codigo=codigo();
        assertStatus(400,() -> service.restablecer(new RestablecerPasswordRequest(codigo,"ClaveOriginal1")));
        restablecer(codigo);
    }
    @Test void rechazaPasswordInvalidaAntesDeConsumirCodigo() {
        solicitar();String codigo=codigo();
        assertStatus(400,() -> service.restablecer(new RestablecerPasswordRequest(codigo,"123")));
        restablecer(codigo);
    }
    @Test void cambiarPasswordPorOtraViaInvalidaCodigoPendiente() {
        solicitar();String codigo=codigo();usuario.cambiarPasswordHash(encoder.encode("OtraClave123"));
        assertStatus(400,() -> restablecer(codigo));
    }
    @Test void cambiarCorreoInvalidaCodigoPendiente() {
        solicitar();String codigo=codigo();usuario.editarPerfil("Ana","otra@profesor.esucar.cl");
        assertStatus(400,() -> restablecer(codigo));
    }
    @Test void cuentaEliminadaNoPuedeRecuperarse() {
        solicitar();String codigo=codigo();when(repo.buscarParaActualizar(1L)).thenReturn(Optional.empty());
        assertStatus(400,() -> restablecer(codigo));
    }
    @Test void falloDeEntregaNoExponeCuentaNiDejaCodigoUtilizable() {
        when(correo.enviar(anyString(),anyString())).thenReturn(false);
        var respuesta=solicitar();String codigo=codigo();
        assertEquals(respuesta,service.solicitar(new RecuperarPasswordRequest("nadie@alumno.esucar.cl")));
        assertStatus(400,() -> restablecer(codigo));
    }
    @Test void smtpNoConfiguradoDevuelve503AntesDeBuscarCuenta() {
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE)).when(correo).comprobarConfiguracion();
        assertStatus(503,this::solicitar);
        verify(repo,never()).findByCorreo(anyString());
    }
    @Test void reiniciarServicioPierdeCodigosTemporales() {
        solicitar();String codigo=codigo();
        service=new PasswordResetService(repo,encoder,auth,correo,clock);
        assertStatus(400,() -> restablecer(codigo));
    }
    private RecuperacionResponse solicitar() { return service.solicitar(new RecuperarPasswordRequest("ana@profesor.esucar.cl")); }
    private void restablecer(String codigo) { service.restablecer(new RestablecerPasswordRequest(codigo,"NuevaClave123")); }
    private String codigo() {
        var captor=ArgumentCaptor.forClass(String.class);
        verify(correo,atLeastOnce()).enviar(eq("ana@profesor.esucar.cl"),captor.capture());
        var valores=captor.getAllValues();return valores.get(valores.size()-1);
    }
    private void assertStatus(int status,Runnable action) {
        assertEquals(status,assertThrows(ResponseStatusException.class,action::run).getStatusCode().value());
    }
}
