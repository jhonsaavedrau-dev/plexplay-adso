package co.plexplay.api.controlador;

import co.plexplay.api.dto.Peticiones.EstudianteDatos;
import co.plexplay.api.dto.Peticiones.IntentoDatos;
import co.plexplay.api.dto.Respuesta;
import co.plexplay.api.modelo.Grupo;
import co.plexplay.api.modelo.Leccion;
import co.plexplay.api.servicio.PanelServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicios del panel docente. Todos requieren el token de sesión.
 * Se sigue el estilo REST: GET consulta, POST crea, PUT actualiza, DELETE elimina.
 */
@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "token")
public class PanelControlador {

    private final PanelServicio servicio;

    public PanelControlador(PanelServicio servicio) {
        this.servicio = servicio;
    }

    /* ------------------------------- grupos ------------------------------- */

    @Tag(name = "2. Grupos")
    @GetMapping("/grupos")
    @Operation(summary = "Listar grupos")
    public Respuesta grupos() {
        return Respuesta.ok("Grupos.", servicio.listarGrupos());
    }

    @Tag(name = "2. Grupos")
    @GetMapping("/grupos/{id}")
    @Operation(summary = "Consultar un grupo", description = "404 si no existe.")
    public Respuesta grupo(@PathVariable Long id) {
        return Respuesta.ok("Grupo.", servicio.grupo(id));
    }

    @Tag(name = "2. Grupos")
    @PostMapping("/grupos")
    @Operation(summary = "Crear un grupo", description = "201 si se crea; 409 si el nombre ya existe.")
    public ResponseEntity<Respuesta> crearGrupo(@Valid @RequestBody Grupo grupo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuesta.ok("Grupo creado.", servicio.guardarGrupo(null, grupo)));
    }

    @Tag(name = "2. Grupos")
    @PutMapping("/grupos/{id}")
    @Operation(summary = "Actualizar un grupo")
    public Respuesta actualizarGrupo(@PathVariable Long id, @Valid @RequestBody Grupo grupo) {
        return Respuesta.ok("Grupo actualizado.", servicio.guardarGrupo(id, grupo));
    }

    @Tag(name = "2. Grupos")
    @DeleteMapping("/grupos/{id}")
    @Operation(summary = "Eliminar un grupo", description = "409 si el grupo tiene estudiantes.")
    public Respuesta eliminarGrupo(@PathVariable Long id) {
        servicio.eliminarGrupo(id);
        return Respuesta.ok("Grupo eliminado.", null);
    }

    /* ----------------------------- estudiantes ----------------------------- */

    @Tag(name = "3. Estudiantes")
    @GetMapping("/estudiantes")
    @Operation(summary = "Listar estudiantes", description = "Filtro opcional ?grupo={id}.")
    public Respuesta estudiantes(@RequestParam(required = false) Long grupo) {
        return Respuesta.ok("Estudiantes.", servicio.listarEstudiantes(grupo));
    }

    @Tag(name = "3. Estudiantes")
    @GetMapping("/estudiantes/{id}")
    @Operation(summary = "Consultar un estudiante")
    public Respuesta estudiante(@PathVariable Long id) {
        return Respuesta.ok("Estudiante.", servicio.estudiante(id));
    }

    @Tag(name = "3. Estudiantes")
    @PostMapping("/estudiantes")
    @Operation(summary = "Registrar un estudiante", description = "Valida nombre y apellido, correo, fecha pasada y que el grupo exista.")
    public ResponseEntity<Respuesta> crearEstudiante(@Valid @RequestBody EstudianteDatos datos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Respuesta.ok("Estudiante registrado.", servicio.guardarEstudiante(null, datos)));
    }

    @Tag(name = "3. Estudiantes")
    @PutMapping("/estudiantes/{id}")
    @Operation(summary = "Actualizar un estudiante")
    public Respuesta actualizarEstudiante(@PathVariable Long id, @Valid @RequestBody EstudianteDatos datos) {
        return Respuesta.ok("Estudiante actualizado.", servicio.guardarEstudiante(id, datos));
    }

    @Tag(name = "3. Estudiantes")
    @DeleteMapping("/estudiantes/{id}")
    @Operation(summary = "Eliminar un estudiante", description = "409 si tiene intentos registrados.")
    public Respuesta eliminarEstudiante(@PathVariable Long id) {
        servicio.eliminarEstudiante(id);
        return Respuesta.ok("Estudiante eliminado.", null);
    }

    /* ------------------------------ lecciones ------------------------------ */

    @Tag(name = "4. Lecciones")
    @GetMapping("/lecciones")
    @Operation(summary = "Listar lecciones", description = "Filtros opcionales ?idioma=fr&nivel=A1 (los dos juntos).")
    public Respuesta lecciones(@RequestParam(required = false) String idioma, @RequestParam(required = false) String nivel) {
        return Respuesta.ok("Lecciones.", servicio.listarLecciones(idioma, nivel));
    }

    @Tag(name = "4. Lecciones")
    @GetMapping("/lecciones/{id}")
    @Operation(summary = "Consultar una lección")
    public Respuesta leccion(@PathVariable Long id) {
        return Respuesta.ok("Lección.", servicio.leccion(id));
    }

    @Tag(name = "4. Lecciones")
    @PostMapping("/lecciones")
    @Operation(summary = "Crear una lección", description = "El código solo admite minúsculas, números y guiones, y no se repite.")
    public ResponseEntity<Respuesta> crearLeccion(@Valid @RequestBody Leccion leccion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuesta.ok("Lección creada.", servicio.guardarLeccion(null, leccion)));
    }

    @Tag(name = "4. Lecciones")
    @PutMapping("/lecciones/{id}")
    @Operation(summary = "Actualizar una lección")
    public Respuesta actualizarLeccion(@PathVariable Long id, @Valid @RequestBody Leccion leccion) {
        return Respuesta.ok("Lección actualizada.", servicio.guardarLeccion(id, leccion));
    }

    @Tag(name = "4. Lecciones")
    @DeleteMapping("/lecciones/{id}")
    @Operation(summary = "Eliminar una lección", description = "409 si ya tiene intentos.")
    public Respuesta eliminarLeccion(@PathVariable Long id) {
        servicio.eliminarLeccion(id);
        return Respuesta.ok("Lección eliminada.", null);
    }

    /* --------------------------- intentos y progreso --------------------------- */

    @Tag(name = "5. Intentos y progreso")
    @PostMapping("/intentos")
    @Operation(summary = "Registrar el intento de un estudiante en una lección", description = "Se aprueba con 70 o más.")
    public ResponseEntity<Respuesta> registrarIntento(@Valid @RequestBody IntentoDatos datos) {
        var intento = servicio.registrarIntento(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuesta.ok(
                intento.isAprobado() ? "Intento registrado: lección aprobada." : "Intento registrado: lección no aprobada.", intento));
    }

    @Tag(name = "5. Intentos y progreso")
    @GetMapping("/estudiantes/{id}/intentos")
    @Operation(summary = "Historial de intentos de un estudiante")
    public Respuesta intentos(@PathVariable Long id) {
        return Respuesta.ok("Intentos.", servicio.intentosDe(id));
    }

    @Tag(name = "5. Intentos y progreso")
    @GetMapping("/estudiantes/{id}/progreso")
    @Operation(summary = "Progreso de un estudiante", description = "Intentos, lecciones aprobadas, XP ganado y promedio.")
    public Respuesta progreso(@PathVariable Long id) {
        return Respuesta.ok("Progreso.", servicio.progresoDe(id));
    }

    @Tag(name = "5. Intentos y progreso")
    @GetMapping("/grupos/{id}/progreso")
    @Operation(summary = "Progreso de todos los estudiantes de un grupo")
    public Respuesta progresoGrupo(@PathVariable Long id) {
        servicio.grupo(id);
        return Respuesta.ok("Progreso del grupo.", servicio.progresoGrupo(id));
    }
}
