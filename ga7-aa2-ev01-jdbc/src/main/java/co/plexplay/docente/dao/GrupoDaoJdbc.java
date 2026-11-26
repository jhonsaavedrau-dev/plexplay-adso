package co.plexplay.docente.dao;

import co.plexplay.docente.conexion.ConexionBD;
import co.plexplay.docente.modelo.Grupo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consultas JDBC sobre la tabla {@code grupo}. */
public class GrupoDaoJdbc {

    private final ConexionBD conexionBD;

    public GrupoDaoJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    /** Lista todos los grupos ordenados por identificador. */
    public List<Grupo> listarTodos() throws SQLException {
        String sql = "SELECT id_grupo, nombre, idioma, nivel FROM grupo ORDER BY id_grupo";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Grupo> grupos = new ArrayList<>();
            while (rs.next()) {
                grupos.add(new Grupo(rs.getInt("id_grupo"), rs.getString("nombre"),
                        rs.getString("idioma"), rs.getString("nivel")));
            }
            return grupos;
        }
    }

    /** Indica si existe un grupo con ese identificador. */
    public boolean existe(int idGrupo) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement("SELECT 1 FROM grupo WHERE id_grupo = ?")) {
            ps.setInt(1, idGrupo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
