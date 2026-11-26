package co.plexplay.lecciones.controlador;

import co.plexplay.lecciones.modelo.Estudiante;
import co.plexplay.lecciones.modelo.Leccion;
import co.plexplay.lecciones.repositorio.EstudianteRepositorio;
import co.plexplay.lecciones.repositorio.LeccionRepositorio;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Convierte el id que llega del formulario (un &lt;select&gt;) en la entidad
 * correspondiente, para que el intento reciba el estudiante y la lección completos.
 */
@Configuration
public class ConversorFormularios implements WebMvcConfigurer {

    private final EstudianteRepositorio estudiantes;
    private final LeccionRepositorio lecciones;

    public ConversorFormularios(EstudianteRepositorio estudiantes, LeccionRepositorio lecciones) {
        this.estudiantes = estudiantes;
        this.lecciones = lecciones;
    }

    @Override
    public void addFormatters(FormatterRegistry registro) {
        registro.addConverter(String.class, Estudiante.class,
                (Converter<String, Estudiante>) id -> id == null || id.isBlank() ? null
                        : estudiantes.findById(Long.valueOf(id)).orElse(null));
        registro.addConverter(String.class, Leccion.class,
                (Converter<String, Leccion>) id -> id == null || id.isBlank() ? null
                        : lecciones.findById(Long.valueOf(id)).orElse(null));
    }
}
