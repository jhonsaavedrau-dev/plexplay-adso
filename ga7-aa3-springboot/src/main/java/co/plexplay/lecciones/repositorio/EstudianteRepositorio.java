package co.plexplay.lecciones.repositorio;

import co.plexplay.lecciones.modelo.Estudiante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consulta de estudiantes. */
public interface EstudianteRepositorio extends JpaRepository<Estudiante, Long> {

    List<Estudiante> findAllByOrderByNombreCompletoAsc();
}
