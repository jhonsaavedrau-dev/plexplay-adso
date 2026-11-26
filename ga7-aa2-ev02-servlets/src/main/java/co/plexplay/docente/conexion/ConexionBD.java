package co.plexplay.docente.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Administra la conexión JDBC con la base de datos del panel docente.
 *
 * <p>Por defecto usa H2 en modo PostgreSQL guardado en el archivo
 * {@code ./datos/panel-docente}. Para conectarse a otro motor basta con cambiar
 * la URL, el usuario y la clave con las variables de entorno
 * {@code PLX_DB_URL}, {@code PLX_DB_USUARIO} y {@code PLX_DB_CLAVE}: las
 * credenciales nunca se escriben en el código.</p>
 */
public final class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:h2:./datos/panel-docente;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";

    private final String url;
    private final String usuario;
    private final String clave;

    /** Crea la conexión leyendo la configuración del entorno. */
    public ConexionBD() {
        this(valorEntorno("PLX_DB_URL", URL_POR_DEFECTO),
             valorEntorno("PLX_DB_USUARIO", "sa"),
             valorEntorno("PLX_DB_CLAVE", ""));
    }

    /** Crea la conexión con valores explícitos (se usa en las pruebas). */
    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    /** Abre una conexión nueva; quien la pide debe cerrarla (try-with-resources). */
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    /**
     * Crea las tablas si no existen y, si la base está vacía, carga los datos
     * de ejemplo.
     */
    public void inicializarEsquema() throws SQLException {
        try (Connection conexion = obtenerConexion();
             Statement sentencia = conexion.createStatement()) {
            ejecutarScript(sentencia, leerRecurso("/schema.sql"));
            try (ResultSet rs = sentencia.executeQuery("SELECT COUNT(*) FROM grupo")) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    ejecutarScript(sentencia, leerRecurso("/datos.sql"));
                }
            }
        }
    }

    private static void ejecutarScript(Statement sentencia, String script) throws SQLException {
        String sinComentarios = script.replaceAll("(?m)^\\s*--.*$", "");
        for (String instruccion : sinComentarios.split(";")) {
            if (!instruccion.isBlank()) {
                sentencia.execute(instruccion.trim());
            }
        }
    }

    private static String leerRecurso(String ruta) {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ruta)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el recurso " + ruta);
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ruta, e);
        }
    }

    private static String valorEntorno(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }
}
