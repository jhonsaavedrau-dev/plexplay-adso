package co.plexplay.lecciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del módulo «Lecciones y progreso» del panel docente de PLEX PLAY.
 * Spring Boot configura el servidor web, la base de datos y las plantillas.
 */
@SpringBootApplication
public class LeccionesAplicacion {

    public static void main(String[] args) {
        SpringApplication.run(LeccionesAplicacion.class, args);
    }
}
