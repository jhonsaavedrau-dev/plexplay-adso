package co.plexplay.lecciones.servicio;

import co.plexplay.lecciones.modelo.Estudiante;
import co.plexplay.lecciones.modelo.Intento;
import co.plexplay.lecciones.repositorio.EstudianteRepositorio;
import co.plexplay.lecciones.repositorio.IntentoRepositorio;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registra intentos y calcula el progreso de cada estudiante (HU-07 y HU-08). */
@Service
public class ProgresoServicio {

    private final IntentoRepositorio intentos;
    private final EstudianteRepositorio estudiantes;

    public ProgresoServicio(IntentoRepositorio intentos, EstudianteRepositorio estudiantes) {
        this.intentos = intentos;
        this.estudiantes = estudiantes;
    }

    @Transactional
    public Intento registrarIntento(Intento intento) {
        return intentos.save(intento);
    }

    public List<Intento> recientes() {
        return intentos.findTop10ByOrderByFechaDescIdDesc();
    }

    public List<Intento> intentosDe(Long idEstudiante) {
        return intentos.findByEstudianteIdOrderByFechaDesc(idEstudiante);
    }

    /**
     * Resumen del progreso de un estudiante. Si una lección tiene varios
     * intentos, cuenta el mejor puntaje; el XP solo se gana con lecciones aprobadas.
     */
    public Resumen resumenDe(Estudiante estudiante) {
        List<Intento> lista = intentos.findByEstudianteIdOrderByFechaDesc(estudiante.getId());
        Map<Long, Intento> mejorPorLeccion = lista.stream().collect(Collectors.toMap(
                i -> i.getLeccion().getId(), Function.identity(),
                (a, b) -> a.getPuntaje() >= b.getPuntaje() ? a : b));
        long aprobadas = mejorPorLeccion.values().stream().filter(Intento::isAprobado).count();
        int xp = mejorPorLeccion.values().stream().filter(Intento::isAprobado)
                .mapToInt(i -> i.getLeccion().getXp()).sum();
        double promedio = lista.stream().mapToInt(Intento::getPuntaje).average().orElse(0);
        return new Resumen(estudiante, lista.size(), (int) aprobadas, xp, Math.round(promedio * 10) / 10.0);
    }

    public List<Resumen> resumenGeneral() {
        return estudiantes.findAllByOrderByNombreCompletoAsc().stream().map(this::resumenDe).toList();
    }

    /** Datos que muestra la tabla de progreso. */
    public record Resumen(Estudiante estudiante, int intentos, int aprobadas, int xpGanado, double promedio) {
    }
}
