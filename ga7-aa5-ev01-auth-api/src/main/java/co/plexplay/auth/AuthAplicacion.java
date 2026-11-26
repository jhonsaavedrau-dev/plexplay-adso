package co.plexplay.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Servicio web de registro e inicio de sesión para docentes de PLEX PLAY. */
@SpringBootApplication
public class AuthAplicacion {

    public static void main(String[] args) {
        SpringApplication.run(AuthAplicacion.class, args);
    }
}
