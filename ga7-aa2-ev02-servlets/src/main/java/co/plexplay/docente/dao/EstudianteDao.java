package co.plexplay.docente.dao;

import co.plexplay.docente.modelo.Estudiante;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Operaciones de acceso a datos (CRUD) sobre la tabla {@code estudiante}. */
public interface EstudianteDao {

    /** Inserta el estudiante y devuelve el identificador generado. */
    int insertar(Estudiante estudiante) throws SQLException;

    /** Busca un estudiante por su identificador. */
    Optional<Estudiante> buscarPorId(int idEstudiante) throws SQLException;

    /** Busca un estudiante por su correo (no distingue mayúsculas). */
    Optional<Estudiante> buscarPorCorreo(String correo) throws SQLException;

    /** Lista los estudiantes activos ordenados por XP, de mayor a menor. */
    List<Estudiante> listarTodos() throws SQLException;

    /** Lista los estudiantes de un grupo. */
    List<Estudiante> listarPorGrupo(int idGrupo) throws SQLException;

    /** Actualiza los datos del estudiante; devuelve true si existía. */
    boolean actualizar(Estudiante estudiante) throws SQLException;

    /** Elimina el estudiante; devuelve true si existía. */
    boolean eliminar(int idEstudiante) throws SQLException;
}
