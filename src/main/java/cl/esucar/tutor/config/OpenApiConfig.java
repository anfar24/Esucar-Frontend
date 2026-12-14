package cl.esucar.tutor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestHeader;
import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI tutorOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("ESUCAR Tutor API").version("1.0")
                        .description("Cuentas, profesores y asignaciones. Usa Authorize con el token "
                                + "opaco devuelto por login (no es JWT). Recuperación simulada por defecto."))
                .schemaRequirement("sesion", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer")
                        .description("Pega solo el token de login, sin el prefijo Bearer."));
    }

    @Bean
    public OperationCustomizer documentarSesion() {
        return (operation, handler) -> {
            for (var parameter : handler.getMethodParameters()) {
                var header = parameter.getParameterAnnotation(RequestHeader.class);
                if (header != null && ("Authorization".equalsIgnoreCase(header.value())
                        || "Authorization".equalsIgnoreCase(header.name()))) {
                    operation.setSecurity(List.of(new SecurityRequirement().addList("sesion")));
                    // Swagger envía Authorization mediante Authorize, no como parámetro duplicado.
                    if (operation.getParameters() != null) {
                        operation.getParameters().removeIf(p -> "header".equals(p.getIn())
                                && "Authorization".equalsIgnoreCase(p.getName()));
                    }
                    break;
                }
            }
            return operation;
        };
    }
}
