package co.plexplay.lecciones.repositorio;

import co.plexplay.lecciones.modelo.Leccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de las lecciones. */
public interface LeccionRepositorio extends JpaRepository<Leccion, Long> {

    Optional<Leccion> findByCodigo(String codigo);

    List<Leccion> findAllByOrderByIdiomaAscNivelAscUnidadAscCodigoAsc();

    List<Leccion> findByIdiomaAndNivelOrderByUnidadAscCodigoAsc(String idioma, String nivel);
}
