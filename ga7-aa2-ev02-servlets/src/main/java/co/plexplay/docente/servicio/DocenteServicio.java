package co.plexplay.docente.servicio;

import co.plexplay.docente.conexion.ConexionBD;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Autenticación de docentes. Las contraseñas se guardan con PBKDF2 y una sal
 * aleatoria por docente; nunca en texto plano.
 */
public class DocenteServicio {

    private static final int ITERACIONES = 120_000;
    private static final int LARGO_CLAVE_BITS = 256;

    private final ConexionBD conexionBD;

    public DocenteServicio(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    /** Crea el docente de demostración la primera vez que se arranca. */
    public void crearDocenteDemoSiNoExiste() throws SQLException {
        try (Connection c = conexionBD.obtenerConexion()) {
            c.createStatement().execute("CREATE TABLE IF NOT EXISTS docente ("
                    + "id_docente SERIAL PRIMARY KEY, nombre VARCHAR(80) NOT NULL, "
                    + "correo VARCHAR(100) NOT NULL UNIQUE, sal VARCHAR(44) NOT NULL, hash VARCHAR(44) NOT NULL)");
            try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM docente")) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    return;
                }
            }
            byte[] sal = new byte[16];
            new SecureRandom().nextBytes(sal);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO docente (nombre, correo, sal, hash) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, "Docente de demostración");
                ps.setString(2, "docente@plexplay.demo");
                ps.setString(3, Base64.getEncoder().encodeToString(sal));
                ps.setString(4, calcularHash("Docente2026", sal));
                ps.executeUpdate();
            }
        }
    }

    /** Devuelve el nombre del docente si el correo y la contraseña coinciden. */
    public Optional<String> autenticar(String correo, String clave) throws SQLException {
        if (correo == null || clave == null || correo.isBlank() || clave.isBlank()) {
            return Optional.empty();
        }
        try (Connection c = conexionBD.obtenerConexion();
             PreparedStatement ps = c.prepareStatement("SELECT nombre, sal, hash FROM docente WHERE LOWER(correo) = LOWER(?)")) {
            ps.setString(1, correo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                byte[] sal = Base64.getDecoder().decode(rs.getString("sal"));
                boolean coincide = java.security.MessageDigest.isEqual(
                        calcularHash(clave, sal).getBytes(), rs.getString("hash").getBytes());
                return coincide ? Optional.of(rs.getString("nombre")) : Optional.empty();
            }
        }
    }

    static String calcularHash(String clave, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LARGO_CLAVE_BITS);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 no disponible", e);
        }
    }
}
