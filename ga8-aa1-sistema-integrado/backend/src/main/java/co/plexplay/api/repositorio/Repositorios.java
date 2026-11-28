package co.plexplay.api.repositorio;

import co.plexplay.api.modelo.Estudiante;
import co.plexplay.api.modelo.Grupo;
import co.plexplay.api.modelo.Intento;
import co.plexplay.api.modelo.Leccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorios Spring Data JPA de la API (las consultas salen del nombre del método). */
// Clase contenedora de tipos anidados (records, interfaces o excepciones): no necesita métodos estáticos.
@SuppressWarnings("PMD.MissingStaticMethodInNonInstantiatableClass")
public final class Repositorios {

    private Repositorios() {
    }

    public interface GrupoRepositorio extends JpaRepository<Grupo, Long> {
        Optional<Grupo> findByNombreIgnoreCase(String nombre);
    }

    public interface EstudianteRepositorio extends JpaRepository<Estudiante, Long> {
        List<Estudiante> findAllByOrderByNombreCompletoAsc();

        List<Estudiante> findByGrupoIdOrderByNombreCompletoAsc(Long idGrupo);

        Optional<Estudiante> findByCorreo(String correo);

        boolean existsByGrupoId(Long idGrupo);
    }

    public interface LeccionRepositorio extends JpaRepository<Leccion, Long> {
        Optional<Leccion> findByCodigo(String codigo);

        List<Leccion> findAllByOrderByIdiomaAscNivelAscUnidadAscCodigoAsc();

        List<Leccion> findByIdiomaAndNivelOrderByUnidadAscCodigoAsc(String idioma, String nivel);
    }

    public interface IntentoRepositorio extends JpaRepository<Intento, Long> {
        List<Intento> findByEstudianteIdOrderByFechaDesc(Long idEstudiante);

        boolean existsByLeccionId(Long idLeccion);

        boolean existsByEstudianteId(Long idEstudiante);
    }
}
