package co.plexplay.auth.controlador;

import co.plexplay.auth.dto.Peticiones.Login;
import co.plexplay.auth.dto.Peticiones.Registro;
import co.plexplay.auth.dto.Peticiones.Respuesta;
import co.plexplay.auth.servicio.AutenticacionServicio;
import co.plexplay.auth.servicio.AutenticacionServicio.ResultadoLogin;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio web REST de autenticación.
 * <pre>
 *   GET  /api/auth/estado    comprueba que el servicio está en línea
 *   POST /api/auth/registro  crea un usuario  (201 Created / 409 Conflict / 400 Bad Request)
 *   POST /api/auth/login     inicia sesión    (200 OK / 401 Unauthorized / 423 Locked / 400)
 * </pre>
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionControlador {

    private final AutenticacionServicio servicio;

    public AutenticacionControlador(AutenticacionServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/estado")
    public Respuesta estado() {
        return Respuesta.ok("Servicio de autenticación de PLEX PLAY en línea.", Map.of("version", "1.0.0"));
    }

    @PostMapping("/registro")
    public ResponseEntity<Respuesta> registrar(@Valid @RequestBody Registro peticion) {
        return servicio.registrar(peticion)
                .map(u -> ResponseEntity.status(HttpStatus.CREATED).body(Respuesta.ok(
                        "Registro exitoso. Ya puedes iniciar sesión.",
                        Map.of("id", u.getId(), "usuario", u.getUsuario(), "nombre", u.getNombre()))))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).body(Respuesta.error(
                        "El usuario «" + peticion.usuario() + "» ya está registrado.", null)));
    }

    @PostMapping("/login")
    public ResponseEntity<Respuesta> login(@Valid @RequestBody Login peticion) {
        ResultadoLogin resultado = servicio.iniciarSesion(peticion);
        return switch (resultado) {
            case CORRECTO -> {
                String nombre = servicio.buscar(peticion.usuario()).map(u -> u.getNombre()).orElse("");
                yield ResponseEntity.ok(Respuesta.ok("Autenticación satisfactoria. Bienvenido(a), " + nombre + ".",
                        Map.of("usuario", peticion.usuario().trim().toLowerCase())));
            }
            case BLOQUEADO -> ResponseEntity.status(HttpStatus.LOCKED).body(Respuesta.error(
                    "Error en la autenticación: la cuenta está bloqueada por 5 minutos tras varios intentos fallidos.", null));
            case INCORRECTO -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Respuesta.error(
                    "Error en la autenticación: usuario o contraseña incorrectos.", null));
        };
    }
}
