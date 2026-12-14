package cl.esucar.tutor.service;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.model.*;
import cl.esucar.tutor.repository.UsuarioRepository;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AuthServiceTests {
    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final MutableClock clock = new MutableClock();
    private final Map<Long, Usuario> base = new LinkedHashMap<>();
    private AuthService auth;

    @BeforeEach void preparar() {
        auth = new AuthService(repo, encoder, clock);
        when(repo.findByCorreo(anyString())).thenAnswer(i -> base.values().stream()
                .filter(u -> u.getCorreo().equals(i.getArgument(0))).findFirst());
        when(repo.existsByCorreo(anyString())).thenAnswer(i -> base.values().stream()
                .anyMatch(u -> u.getCorreo().equals(i.getArgument(0))));
        when(repo.buscarParaActualizar(anyLong())).thenAnswer(i -> Optional.ofNullable(base.get(i.getArgument(0))));
        when(repo.save(any(Usuario.class))).thenAnswer(i -> guardar(i.getArgument(0)));
        when(repo.saveAndFlush(any(Usuario.class))).thenAnswer(i -> guardar(i.getArgument(0)));
    }

    @Test void registraAlumnoNormalizaCorreoYGuardaHash() {
        var respuesta = auth.registrar(registro(" HUGO@ALUMNO.ESUCAR.CL "));
        assertEquals("hugo@alumno.esucar.cl", respuesta.getCorreo());
        assertEquals(Rol.ESTUDIANTE, respuesta.getRol());
        assertTrue(encoder.matches("ClaveOriginal1", base.get(respuesta.getId()).getPasswordHash()));
        assertNotEquals("ClaveOriginal1", base.get(respuesta.getId()).getPasswordHash());
    }
    @Test void registraProfesor() {
        assertEquals(Rol.PROFESOR, auth.registrar(registro("ana@profesor.esucar.cl")).getRol());
    }
    @Test void rechazaCorreoDuplicado() {
        auth.registrar(registro("hugo@alumno.esucar.cl"));
        assertStatus(409, () -> auth.registrar(registro("HUGO@ALUMNO.ESUCAR.CL")));
    }
    @Test void rechazaDominioNoPermitido() {
        assertStatus(400, () -> auth.registrar(registro("hugo@gmail.com")));
        assertStatus(400, () -> auth.registrar(registro("a@alumno.esucar.cl.otro.com")));
    }
    @Test void rechazaPasswordCortaYUnicodeDemasiadoLargo() {
        var request = registro("hugo@alumno.esucar.cl");
        request.setPassword("123");
        assertStatus(400, () -> auth.registrar(request));
        request.setPassword("ñ".repeat(40));
        assertStatus(400, () -> auth.registrar(request));
        request.setPassword(" ".repeat(8));
        assertStatus(400, () -> auth.registrar(request));
    }
    @Test void loginCreaTokenYPermiteConsultarCuenta() {
        crearAlumno();
        var login = login("HUGO@ALUMNO.ESUCAR.CL", "ClaveOriginal1");
        assertNotNull(UUID.fromString(login.getToken()));
        assertEquals(login.getUsuario().getId(), auth.obtenerUsuario("Bearer "+login.getToken()).getId());
    }
    @Test void loginRechazaCuentaInexistenteYClaveIncorrecta() {
        assertStatus(401, () -> login("nadie@alumno.esucar.cl", "ClaveOriginal1"));
        crearAlumno();
        assertStatus(401, () -> login("hugo@alumno.esucar.cl", "Incorrecta123"));
        assertStatus(401, () -> login("hugo@alumno.esucar.cl", "ñ".repeat(50)));
    }
    @Test void rechazaCabecerasAusentesMalformadasYTokenDesconocido() {
        for (String cabecera : new String[]{null,"","Bearer ","Basic abc","Bearer falso"}) {
            assertStatus(401, () -> auth.obtenerUsuario(cabecera));
        }
    }
    @Test void sesionVenceExactamenteALasDosHoras() {
        String token = tokenAlumno();
        clock.avanzar(Duration.ofHours(2));
        assertStatus(401, () -> auth.obtenerUsuario(token));
        assertStatus(401, () -> auth.obtenerUsuario(token));
    }
    @Test void sesionDeCuentaEliminadaEsInvalida() {
        String token = tokenAlumno(); base.clear();
        assertStatus(401, () -> auth.obtenerUsuario(token));
    }
    @Test void editarNombreMantieneIdRolYSesion() {
        String token = tokenAlumno();
        var antes = auth.obtenerUsuario(token);
        var despues = auth.editarPerfil(token, new EditarPerfilRequest(" Hugo Actualizado ",null));
        assertEquals("Hugo Actualizado", despues.getNombre());
        assertEquals(antes.getId(), despues.getId());
        assertEquals(antes.getRol(), despues.getRol());
        assertEquals("Hugo Actualizado", auth.obtenerUsuario(token).getNombre());
    }
    @Test void cambiarCorreoInvalidaTodasLasSesionesYConservaPassword() {
        String primero = tokenAlumno();
        String segundo = "Bearer "+login("hugo@alumno.esucar.cl", "ClaveOriginal1").getToken();
        var usuario = auth.editarPerfil(primero,
                new EditarPerfilRequest("Hugo", " NUEVO@ALUMNO.ESUCAR.CL "));
        assertEquals("nuevo@alumno.esucar.cl", usuario.getCorreo());
        assertStatus(401, () -> auth.obtenerUsuario(primero));
        assertStatus(401, () -> auth.obtenerUsuario(segundo));
        assertNotNull(login("nuevo@alumno.esucar.cl", "ClaveOriginal1").getToken());
    }
    @Test void correoIgualNormalizadoNoCierraSesion() {
        String token = tokenAlumno();
        auth.editarPerfil(token, new EditarPerfilRequest("Hugo", "HUGO@ALUMNO.ESUCAR.CL"));
        assertNotNull(auth.obtenerUsuario(token));
    }
    @Test void noPermiteCambiarRolConCorreo() {
        String token = tokenAlumno();
        assertStatus(400, () -> auth.editarPerfil(token,
                new EditarPerfilRequest("Hugo", "hugo@profesor.esucar.cl")));
    }
    @Test void noPermiteCorreoAjenoDuplicado() {
        String token = tokenAlumno();
        auth.registrar(registro("otro@alumno.esucar.cl"));
        assertStatus(409, () -> auth.editarPerfil(token,
                new EditarPerfilRequest("Hugo", "otro@alumno.esucar.cl")));
    }
    @Test void cambiarClaveRequiereLaActualCorrecta() {
        String token = tokenAlumno();
        assertStatus(400, () -> auth.cambiarPassword(token,
                new CambiarPasswordRequest("Incorrecta123", "NuevaClave123")));
        assertNotNull(auth.obtenerUsuario(token));
    }
    @Test void cambiarClaveRechazaReutilizacionYClaveInvalida() {
        String token = tokenAlumno();
        assertStatus(400, () -> auth.cambiarPassword(token,
                new CambiarPasswordRequest("ClaveOriginal1", "ClaveOriginal1")));
        assertStatus(400, () -> auth.cambiarPassword(token,
                new CambiarPasswordRequest("ClaveOriginal1", "123")));
    }
    @Test void cambiarClaveRevocaSesionesYPermiteSoloNuevaClave() {
        String primero = tokenAlumno();
        String segundo = "Bearer "+login("hugo@alumno.esucar.cl", "ClaveOriginal1").getToken();
        auth.cambiarPassword(primero, new CambiarPasswordRequest("ClaveOriginal1", "NuevaClave123"));
        assertStatus(401, () -> auth.obtenerUsuario(primero));
        assertStatus(401, () -> auth.obtenerUsuario(segundo));
        assertStatus(401, () -> login("hugo@alumno.esucar.cl", "ClaveOriginal1"));
        assertNotNull(login("hugo@alumno.esucar.cl", "NuevaClave123").getToken());
    }
    @Test void logoutRevocaSoloElTokenUsado() {
        String primero = tokenAlumno();
        String segundo = "Bearer "+login("hugo@alumno.esucar.cl", "ClaveOriginal1").getToken();
        auth.cerrarSesion(primero);
        assertStatus(401, () -> auth.obtenerUsuario(primero));
        assertNotNull(auth.obtenerUsuario(segundo));
    }

    private RegistroRequest registro(String correo) {
        var datos = new RegistroRequest();datos.setNombre("Hugo");datos.setCorreo(correo);
        datos.setPassword("ClaveOriginal1");return datos;
    }
    private void crearAlumno() { auth.registrar(registro("hugo@alumno.esucar.cl")); }
    private String tokenAlumno() { crearAlumno();return "Bearer "+login("hugo@alumno.esucar.cl","ClaveOriginal1").getToken(); }
    private LoginResponse login(String correo,String password) {
        var datos=new LoginRequest();datos.setCorreo(correo);datos.setPassword(password);
        return auth.iniciarSesion(datos);
    }
    private Usuario guardar(Usuario usuario) {
        if(usuario.getId()==null) ReflectionTestUtils.setField(usuario,"id",(long)base.size()+1);
        base.put(usuario.getId(),usuario);return usuario;
    }
    private void assertStatus(int status,Runnable action) {
        var error=assertThrows(ResponseStatusException.class,action::run);
        assertEquals(status,error.getStatusCode().value());
    }
}
