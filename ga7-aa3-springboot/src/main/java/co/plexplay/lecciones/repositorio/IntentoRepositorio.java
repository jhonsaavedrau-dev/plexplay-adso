package co.plexplay.lecciones.repositorio;

import co.plexplay.lecciones.modelo.Intento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de los intentos. */
public interface IntentoRepositorio extends JpaRepository<Intento, Long> {

    List<Intento> findByEstudianteIdOrderByFechaDesc(Long idEstudiante);

    List<Intento> findTop10ByOrderByFechaDescIdDesc();

    boolean existsByLeccionId(Long idLeccion);
}
