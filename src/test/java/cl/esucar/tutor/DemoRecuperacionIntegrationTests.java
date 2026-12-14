package cl.esucar.tutor;

import cl.esucar.tutor.repository.*;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class DemoRecuperacionIntegrationTests {
    @Autowired WebApplicationContext context;
    @Autowired UsuarioRepository usuarios;
    @Autowired PerfilProfesorRepository perfiles;
    @Autowired AsignacionRepository asignaciones;
    MockMvc mvc;

    @BeforeEach void preparar() {
        mvc=MockMvcBuilders.webAppContextSetup(context).build();
        asignaciones.deleteAll();perfiles.deleteAll();usuarios.deleteAll();
    }

    @Test void porDefectoSinPerfilDemoMuestraCodigoValidoDeUnSoloUso() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Demo\",\"correo\":\"demo@alumno.esucar.cl\",\"password\":\"ClaveOriginal1\"}"))
                .andExpect(status().isCreated());
        String response=mvc.perform(post("/api/auth/recuperar-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"demo@alumno.esucar.cl\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.codigoSimulado").isString())
                .andExpect(jsonPath("$.venceEn").exists()).andReturn().getResponse().getContentAsString();
        String codigo=JsonPath.read(response,"$.codigoSimulado");
        assertTrue(codigo.matches("[A-Za-z0-9_-]{43}"));
        String body="{\"token\":\""+codigo+"\",\"passwordNueva\":\"NuevaClave123\"}";
        mvc.perform(post("/api/auth/restablecer-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/restablecer-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"demo@alumno.esucar.cl\",\"password\":\"NuevaClave123\"}"))
                .andExpect(status().isOk());
    }

    @Test void cuentaInexistenteNoGeneraCodigo() throws Exception {
        mvc.perform(post("/api/auth/recuperar-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"nadie@alumno.esucar.cl\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.codigoSimulado").doesNotExist());
    }
}
