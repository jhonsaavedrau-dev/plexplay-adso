package co.plexplay.auth.servicio;

import co.plexplay.auth.dto.Peticiones.Login;
import co.plexplay.auth.dto.Peticiones.Registro;
import co.plexplay.auth.modelo.Usuario;
import co.plexplay.auth.repositorio.UsuarioRepositorio;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de registro e inicio de sesión.
 * <ul>
 *   <li>Las contraseñas se guardan con BCrypt (costo 10).</li>
 *   <li>El mensaje de error es el mismo si el usuario no existe o si la clave es
 *       incorrecta, para no revelar qué usuarios existen.</li>
 *   <li>Tras 5 intentos fallidos seguidos la cuenta se bloquea 5 minutos.</li>
 * </ul>
 */
@Service
public class AutenticacionServicio {

    public static final int MAX_FALLOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(5);

    private final UsuarioRepositorio usuarios;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder(10);
    /** Hash de una clave que nadie usa; sirve para igualar el tiempo de respuesta. */
    private final String hashFicticio = cifrador.encode("clave-ficticia-para-igualar-tiempos");

    public AutenticacionServicio(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    /** Resultado de un intento de inicio de sesión. */
    public enum ResultadoLogin { CORRECTO, INCORRECTO, BLOQUEADO }

    /** Registra un usuario nuevo. Devuelve vacío si el usuario ya existe. */
    @Transactional
    public Optional<Usuario> registrar(Registro peticion) {
        String usuario = normalizar(peticion.usuario());
        if (usuarios.existsByUsuario(usuario)) {
            return Optional.empty();
        }
        Usuario nuevo = new Usuario();
        nuevo.setUsuario(usuario);
        nuevo.setNombre(peticion.nombre().trim());
        nuevo.setHashClave(cifrador.encode(peticion.clave()));
        return Optional.of(usuarios.save(nuevo));
    }

    /** Verifica usuario y contraseña y lleva la cuenta de intentos fallidos. */
    @Transactional
    public ResultadoLogin iniciarSesion(Login peticion) {
        Optional<Usuario> encontrado = usuarios.findByUsuario(normalizar(peticion.usuario()));
        if (encontrado.isEmpty()) {
            // Se calcula un hash igual para que la respuesta tarde lo mismo exista o no el usuario
            cifrador.matches(peticion.clave(), hashFicticio);
            return ResultadoLogin.INCORRECTO;
        }
        Usuario u = encontrado.get();
        if (u.getBloqueadoHasta() != null && u.getBloqueadoHasta().isAfter(Instant.now())) {
            return ResultadoLogin.BLOQUEADO;
        }
        if (cifrador.matches(peticion.clave(), u.getHashClave())) {
            u.setIntentosFallidos(0);
            u.setBloqueadoHasta(null);
            return ResultadoLogin.CORRECTO;
        }
        u.setIntentosFallidos(u.getIntentosFallidos() + 1);
        if (u.getIntentosFallidos() >= MAX_FALLOS) {
            u.setBloqueadoHasta(Instant.now().plus(BLOQUEO));
            u.setIntentosFallidos(0);
        }
        return ResultadoLogin.INCORRECTO;
    }

    public Optional<Usuario> buscar(String usuario) {
        return usuarios.findByUsuario(normalizar(usuario));
    }

    private static String normalizar(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase(Locale.ROOT);
    }
}
