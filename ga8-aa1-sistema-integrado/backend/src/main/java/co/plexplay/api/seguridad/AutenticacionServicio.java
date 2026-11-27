package co.plexplay.api.seguridad;

import co.plexplay.api.seguridad.Repositorios.SesionRepositorio;
import co.plexplay.api.seguridad.Repositorios.UsuarioRepositorio;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro, inicio de sesión y validación de tokens.
 * El token es aleatorio (32 bytes), dura 8 horas y se guarda solo su hash.
 */
@Service
public class AutenticacionServicio {

    public static final Duration DURACION_SESION = Duration.ofHours(8);
    private static final int MAX_FALLOS = 5;

    private final UsuarioRepositorio usuarios;
    private final SesionRepositorio sesiones;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder(10);
    private final String hashFicticio = cifrador.encode("clave-ficticia-para-igualar-tiempos");
    private final SecureRandom aleatorio = new SecureRandom();

    public AutenticacionServicio(UsuarioRepositorio usuarios, SesionRepositorio sesiones) {
        this.usuarios = usuarios;
        this.sesiones = sesiones;
    }

    public enum Resultado { CORRECTO, INCORRECTO, BLOQUEADO }

    /** Resultado de un inicio de sesión: si fue correcto trae el token. */
    public record Login(Resultado resultado, String token, Usuario usuario) {
    }

    @Transactional
    public Optional<Usuario> registrar(String usuario, String nombre, String clave) {
        String u = normalizar(usuario);
        if (usuarios.existsByUsuario(u)) {
            return Optional.empty();
        }
        Usuario nuevo = new Usuario();
        nuevo.setUsuario(u);
        nuevo.setNombre(nombre.trim());
        nuevo.setHashClave(cifrador.encode(clave));
        return Optional.of(usuarios.save(nuevo));
    }

    @Transactional
    public Login iniciarSesion(String usuario, String clave) {
        Optional<Usuario> encontrado = usuarios.findByUsuario(normalizar(usuario));
        if (encontrado.isEmpty()) {
            cifrador.matches(clave, hashFicticio);
            return new Login(Resultado.INCORRECTO, null, null);
        }
        Usuario u = encontrado.get();
        if (u.getBloqueadoHasta() != null && u.getBloqueadoHasta().isAfter(Instant.now())) {
            return new Login(Resultado.BLOQUEADO, null, u);
        }
        if (!cifrador.matches(clave, u.getHashClave())) {
            u.setIntentosFallidos(u.getIntentosFallidos() + 1);
            if (u.getIntentosFallidos() >= MAX_FALLOS) {
                u.setBloqueadoHasta(Instant.now().plus(Duration.ofMinutes(5)));
                u.setIntentosFallidos(0);
            }
            return new Login(Resultado.INCORRECTO, null, null);
        }
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        sesiones.borrarVencidas(Instant.now());
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.save(new Sesion(sha256(token), u, Instant.now().plus(DURACION_SESION)));
        return new Login(Resultado.CORRECTO, token, u);
    }

    /** Devuelve el usuario dueño del token, si el token existe y no ha vencido. */
    public Optional<Usuario> validarToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return sesiones.findById(sha256(token))
                .filter(s -> s.getExpira().isAfter(Instant.now()))
                .map(Sesion::getUsuario);
    }

    @Transactional
    public void cerrarSesion(String token) {
        if (token != null) {
            sesiones.deleteById(sha256(token));
        }
    }

    static String sha256(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String normalizar(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase(Locale.ROOT);
    }
}
