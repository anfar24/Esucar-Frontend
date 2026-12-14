package cl.esucar.tutor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class OpenApiIntegrationTests {
    @Autowired WebApplicationContext context;

    @Test void publicaContratoConSesionSoloEnRutasProtegidas() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).build().perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("ESUCAR Tutor API"))
                .andExpect(jsonPath("$.components.securitySchemes.sesion.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/usuarios/mi-perfil'].get.security[0].sesion").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/recuperar-password'].post.security").doesNotExist());
    }

    @Test void sirveLaInterfazSwagger() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).build().perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Swagger UI")));
    }
}
