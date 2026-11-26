package co.plexplay.docente.dao;

import co.plexplay.docente.conexion.ConexionBD;
import co.plexplay.docente.modelo.Estudiante;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link EstudianteDao}.
 *
 * <p>Todas las consultas usan {@link PreparedStatement} con parámetros, nunca
 * concatenación de texto, para evitar la inyección SQL.</p>
 */
public class EstudianteDaoJdbc implements EstudianteDao {

    private static final String SQL_INSERTAR =
            "INSERT INTO estudiante (id_grupo, nombre_completo, correo, fecha_nacimiento, xp_total, racha_dias) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_COLUMNAS =
            "SELECT id_estudiante, id_grupo, nombre_completo, correo, fecha_nacimiento, xp_total, racha_dias, activo "
            + "FROM estudiante ";
    private static final String SQL_ACTUALIZAR =
            "UPDATE estudiante SET id_grupo = ?, nombre_completo = ?, correo = ?, fecha_nacimiento = ?, "
            + "xp_total = ?, racha_dias = ?, activo = ? WHERE id_estudiante = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM estudiante WHERE id_estudiante = ?";

    private final ConexionBD conexionBD;

    public EstudianteDaoJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public int insertar(Estudiante estudiante) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, estudiante.getIdGrupo());
            ps.setString(2, estudiante.getNombreCompleto());
            ps.setString(3, estudiante.getCorreo());
            ps.setDate(4, Date.valueOf(estudiante.getFechaNacimiento()));
            ps.setInt(5, estudiante.getXpTotal());
            ps.setInt(6, estudiante.getRachaDias());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                int id = claves.getInt(1);
                estudiante.setIdEstudiante(id);
                return id;
            }
        }
    }

    @Override
    public Optional<Estudiante> buscarPorId(int idEstudiante) throws SQLException {
        return buscarUno(SQL_COLUMNAS + "WHERE id_estudiante = ?", ps -> ps.setInt(1, idEstudiante));
    }

    @Override
    public Optional<Estudiante> buscarPorCorreo(String correo) throws SQLException {
        return buscarUno(SQL_COLUMNAS + "WHERE LOWER(correo) = LOWER(?)", ps -> ps.setString(1, correo));
    }

    @Override
    public List<Estudiante> listarTodos() throws SQLException {
        return buscarVarios(SQL_COLUMNAS + "WHERE activo = TRUE ORDER BY xp_total DESC", ps -> { });
    }

    @Override
    public List<Estudiante> listarPorGrupo(int idGrupo) throws SQLException {
        return buscarVarios(SQL_COLUMNAS + "WHERE id_grupo = ? ORDER BY nombre_completo", ps -> ps.setInt(1, idGrupo));
    }

    @Override
    public boolean actualizar(Estudiante estudiante) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setInt(1, estudiante.getIdGrupo());
            ps.setString(2, estudiante.getNombreCompleto());
            ps.setString(3, estudiante.getCorreo());
            ps.setDate(4, Date.valueOf(estudiante.getFechaNacimiento()));
            ps.setInt(5, estudiante.getXpTotal());
            ps.setInt(6, estudiante.getRachaDias());
            ps.setBoolean(7, estudiante.isActivo());
            ps.setInt(8, estudiante.getIdEstudiante());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(int idEstudiante) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idEstudiante);
            return ps.executeUpdate() == 1;
        }
    }

    /* ------------------------------------------------------------------ */

    /** Asigna los parámetros de una consulta preparada. */
    @FunctionalInterface
    private interface Parametros {
        void asignar(PreparedStatement ps) throws SQLException;
    }

    private Optional<Estudiante> buscarUno(String sql, Parametros parametros) throws SQLException {
        List<Estudiante> lista = buscarVarios(sql, parametros);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    private List<Estudiante> buscarVarios(String sql, Parametros parametros) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            parametros.asignar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Estudiante> resultado = new ArrayList<>();
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
                return resultado;
            }
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Estudiante. */
    private static Estudiante mapear(ResultSet rs) throws SQLException {
        Estudiante e = new Estudiante();
        e.setIdEstudiante(rs.getInt("id_estudiante"));
        e.setIdGrupo(rs.getInt("id_grupo"));
        e.setNombreCompleto(rs.getString("nombre_completo"));
        e.setCorreo(rs.getString("correo"));
        e.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
        e.setXpTotal(rs.getInt("xp_total"));
        e.setRachaDias(rs.getInt("racha_dias"));
        e.setActivo(rs.getBoolean("activo"));
        return e;
    }
}
