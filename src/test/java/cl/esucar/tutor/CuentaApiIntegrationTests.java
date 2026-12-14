package cl.esucar.tutor;

import cl.esucar.tutor.repository.*;
import cl.esucar.tutor.service.PasswordResetDelivery;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(CuentaApiIntegrationTests.Config.class)
class CuentaApiIntegrationTests {
    @TestConfiguration
    static class Config {
        @Bean @Primary TestMail testMail() { return new TestMail(); }
        @Bean @Primary BCryptPasswordEncoder fastEncoder() { return new BCryptPasswordEncoder(4); }
    }
    static class TestMail implements PasswordResetDelivery {
        final Map<String,String> codigos=new ConcurrentHashMap<>();
        public void comprobarConfiguracion() { }
        public boolean enviar(String correo,String codigo) { codigos.put(correo,codigo);return true; }
    }
    @Autowired WebApplicationContext context;
    @Autowired UsuarioRepository usuarios;
    @Autowired PerfilProfesorRepository perfiles;
    @Autowired AsignacionRepository asignaciones;
    @Autowired TestMail correo;
    MockMvc mvc;

    @BeforeEach void preparar() {
        mvc=MockMvcBuilders.webAppContextSetup(context).build();
        asignaciones.deleteAll();perfiles.deleteAll();usuarios.deleteAll();correo.codigos.clear();
    }

    @Test void registroLoginPerfilYNombreActualizadoSinExponerHash() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(put("/api/usuarios/mi-perfil").header("Authorization",token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Ana Actualizada\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana Actualizada"))
                .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/api/usuarios/mi-perfil").header("Authorization",token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana Actualizada"));
    }

    @Test void perfilSinSesionDevuelve401() throws Exception {
        mvc.perform(put("/api/usuarios/mi-perfil").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.mensaje").exists());
    }

    @Test void validacionDevuelveCamposSinFiltrarValoresSensibles() throws Exception {
        mvc.perform(put("/api/usuarios/mi-perfil").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\",\"correo\":\"no-es-correo\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.correo").exists());
    }

    @Test void cambiarPasswordRevocaTokenYFuncionaConNuevaClave() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(put("/api/auth/password").header("Authorization",token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"passwordActual\":\"ClaveOriginal1\",\"passwordNueva\":\"NuevaClave123\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/auth/yo").header("Authorization",token)).andExpect(status().isUnauthorized());
        login("NuevaClave123");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("ClaveOriginal1"))).andExpect(status().isUnauthorized());
    }

    @Test void cambiarCorreoObligaAIniciarSesionConElNuevo() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(put("/api/usuarios/mi-perfil").header("Authorization",token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"otra@profesor.esucar.cl\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.correo").value("otra@profesor.esucar.cl"));
        mvc.perform(get("/api/auth/yo").header("Authorization",token)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"otra@profesor.esucar.cl\",\"password\":\"ClaveOriginal1\"}"))
                .andExpect(status().isOk());
    }

    @Test void noPermiteCambiarRolNiDuplicarCorreo() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(put("/api/usuarios/mi-perfil").header("Authorization",token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"ana@alumno.esucar.cl\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Otra\",\"correo\":\"otra@profesor.esucar.cl\",\"password\":\"ClaveOriginal1\"}"))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/usuarios/mi-perfil").header("Authorization",token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"otra@profesor.esucar.cl\"}"))
                .andExpect(status().isConflict());
    }

    @Test void recuperacionCompletaConCorreoSimuladoYCodigoDeUnSoloUso() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(post("/api/auth/recuperar-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@profesor.esucar.cl\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").doesNotExist()).andExpect(jsonPath("$.codigoSimulado").doesNotExist());
        String codigo=correo.codigos.get("ana@profesor.esucar.cl");
        String body="{\"token\":\""+codigo+"\",\"passwordNueva\":\"NuevaClave123\"}";
        mvc.perform(post("/api/auth/restablecer-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/restablecer-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/auth/yo").header("Authorization",token)).andExpect(status().isUnauthorized());
        login("NuevaClave123");
    }

    @Test void correoDesconocidoDevuelveMensajeGenerico() throws Exception {
        mvc.perform(post("/api/auth/recuperar-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"nadie@alumno.esucar.cl\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mensaje").exists())
                .andExpect(jsonPath("$.token").doesNotExist()).andExpect(jsonPath("$.codigoSimulado").doesNotExist());
    }

    @Test void codigoMalFormadoYPasswordCortaDevuelven400() throws Exception {
        mvc.perform(post("/api/auth/restablecer-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"incorrecto\",\"passwordNueva\":\"123\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.token").exists())
                .andExpect(jsonPath("$.campos.passwordNueva").exists());
    }

    @Test void logoutYJsonInvalido() throws Exception {
        registrar();String token=login("ClaveOriginal1");
        mvc.perform(post("/api/auth/logout").header("Authorization",token)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/yo").header("Authorization",token)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").exists());
    }

    private void registrar() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"ana@profesor.esucar.cl\",\"password\":\"ClaveOriginal1\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("PROFESOR"));
    }
    private String login(String password) throws Exception {
        String json=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(password))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+com.jayway.jsonpath.JsonPath.read(json,"$.token");
    }
    private String loginJson(String password) {
        return "{\"correo\":\"ana@profesor.esucar.cl\",\"password\":\""+password+"\"}";
    }
}
