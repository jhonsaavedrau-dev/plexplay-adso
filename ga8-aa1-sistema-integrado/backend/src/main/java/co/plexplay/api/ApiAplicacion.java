package co.plexplay.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** API REST del panel docente de PLEX PLAY. */
@SpringBootApplication
@EnableJpaRepositories(considerNestedRepositories = true)
@OpenAPIDefinition(info = @Info(title = "API del panel docente de PLEX PLAY", version = "1.0.0",
        description = "Servicios para gestionar grupos, estudiantes, lecciones, intentos y progreso. "
                + "Primero se inicia sesión en /api/auth/login y el token se envía como «Authorization: Bearer <token>»."))
@SecurityScheme(name = "token", type = SecuritySchemeType.HTTP, scheme = "bearer")
// PMD pide un constructor privado, pero Spring necesita instanciar esta clase de configuración.
@SuppressWarnings("PMD.UseUtilityClass")
public class ApiAplicacion {

    public static void main(String[] args) {
        SpringApplication.run(ApiAplicacion.class, args);
    }
}
