package co.plexplay.api.controlador;

import co.plexplay.api.dto.Peticiones.Login;
import co.plexplay.api.dto.Peticiones.Registro;
import co.plexplay.api.dto.Respuesta;
import co.plexplay.api.seguridad.AutenticacionServicio;
import co.plexplay.api.seguridad.FiltroToken;
import co.plexplay.api.seguridad.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Registro, inicio y cierre de sesión de docentes. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticación", description = "Registro e inicio de sesión. El login devuelve el token para los demás servicios.")
public class AutenticacionControlador {

    private final AutenticacionServicio servicio;

    public AutenticacionControlador(AutenticacionServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar un docente", description = "201 si se crea, 409 si el usuario ya existe, 400 si los datos no son válidos.")
    public ResponseEntity<Respuesta> registrar(@Valid @RequestBody Registro p) {
        return servicio.registrar(p.usuario(), p.nombre(), p.clave())
                .map(u -> ResponseEntity.status(HttpStatus.CREATED).body(Respuesta.ok("Registro exitoso.",
                        Map.of("id", u.getId(), "usuario", u.getUsuario(), "nombre", u.getNombre()))))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Respuesta.error("El usuario «" + p.usuario() + "» ya está registrado.", null)));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "200 con el token si los datos son correctos; 401 si no; 423 si la cuenta está bloqueada.")
    public ResponseEntity<Respuesta> login(@Valid @RequestBody Login p) {
        AutenticacionServicio.Login r = servicio.iniciarSesion(p.usuario(), p.clave());
        return switch (r.resultado()) {
            case CORRECTO -> ResponseEntity.ok(Respuesta.ok("Autenticación satisfactoria.", Map.of(
                    "token", r.token(), "tipo", "Bearer",
                    "expiraEnSegundos", AutenticacionServicio.DURACION_SESION.toSeconds(),
                    "nombre", r.usuario().getNombre())));
            case BLOQUEADO -> ResponseEntity.status(HttpStatus.LOCKED)
                    .body(Respuesta.error("Error en la autenticación: cuenta bloqueada por 5 minutos.", null));
            case INCORRECTO -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Respuesta.error("Error en la autenticación: usuario o contraseña incorrectos.", null));
        };
    }

    @GetMapping("/yo")
    @Operation(summary = "Datos del docente con sesión", security = @SecurityRequirement(name = "token"))
    public Respuesta yo(HttpServletRequest peticion) {
        Usuario u = (Usuario) peticion.getAttribute(FiltroToken.ATRIBUTO_USUARIO);
        return Respuesta.ok("Sesión activa.", Map.of("usuario", u.getUsuario(), "nombre", u.getNombre()));
    }

    @PostMapping("/salir")
    @Operation(summary = "Cerrar sesión", description = "Invalida el token.", security = @SecurityRequirement(name = "token"))
    public Respuesta salir(@RequestHeader("Authorization") String encabezado) {
        servicio.cerrarSesion(encabezado.substring(7).trim());
        return Respuesta.ok("Sesión cerrada.", null);
    }
}
