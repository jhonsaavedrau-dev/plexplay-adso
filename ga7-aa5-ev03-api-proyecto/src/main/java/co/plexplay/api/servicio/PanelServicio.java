package co.plexplay.api.servicio;

import co.plexplay.api.dto.Peticiones.EstudianteDatos;
import co.plexplay.api.dto.Peticiones.IntentoDatos;
import co.plexplay.api.modelo.Estudiante;
import co.plexplay.api.modelo.Grupo;
import co.plexplay.api.modelo.Intento;
import co.plexplay.api.modelo.Leccion;
import co.plexplay.api.repositorio.Repositorios.EstudianteRepositorio;
import co.plexplay.api.repositorio.Repositorios.GrupoRepositorio;
import co.plexplay.api.repositorio.Repositorios.IntentoRepositorio;
import co.plexplay.api.repositorio.Repositorios.LeccionRepositorio;
import co.plexplay.api.servicio.ErroresNegocio.Conflicto;
import co.plexplay.api.servicio.ErroresNegocio.NoEncontrado;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas del negocio del panel docente: grupos, estudiantes, lecciones, intentos y progreso. */
@Service
public class PanelServicio {

    private final GrupoRepositorio grupos;
    private final EstudianteRepositorio estudiantes;
    private final LeccionRepositorio lecciones;
    private final IntentoRepositorio intentos;
    private final Validator validador;

    public PanelServicio(GrupoRepositorio grupos, EstudianteRepositorio estudiantes, LeccionRepositorio lecciones,
                         IntentoRepositorio intentos, Validator validador) {
        this.grupos = grupos;
        this.estudiantes = estudiantes;
        this.lecciones = lecciones;
        this.intentos = intentos;
        this.validador = validador;
    }

    /* ------------------------------- grupos ------------------------------- */

    public List<Grupo> listarGrupos() {
        return grupos.findAll();
    }

    public Grupo grupo(Long id) {
        return grupos.findById(id).orElseThrow(() -> new NoEncontrado("No existe el grupo " + id + "."));
    }

    @Transactional
    public Grupo guardarGrupo(Long id, Grupo datos) {
        grupos.findByNombreIgnoreCase(datos.getNombre()).filter(g -> !g.getId().equals(id)).ifPresent(g -> {
            throw new Conflicto("Ya existe un grupo llamado «" + datos.getNombre() + "».");
        });
        if (id != null) {
            grupo(id);
        }
        datos.setId(id);
        return grupos.save(datos);
    }

    @Transactional
    public void eliminarGrupo(Long id) {
        grupo(id);
        if (estudiantes.existsByGrupoId(id)) {
            throw new Conflicto("No se puede eliminar: el grupo tiene estudiantes.");
        }
        grupos.deleteById(id);
    }

    /* ----------------------------- estudiantes ----------------------------- */

    public List<Estudiante> listarEstudiantes(Long idGrupo) {
        return idGrupo == null ? estudiantes.findAllByOrderByNombreCompletoAsc()
                : estudiantes.findByGrupoIdOrderByNombreCompletoAsc(idGrupo);
    }

    public Estudiante estudiante(Long id) {
        return estudiantes.findById(id).orElseThrow(() -> new NoEncontrado("No existe el estudiante " + id + "."));
    }

    @Transactional
    public Estudiante guardarEstudiante(Long id, EstudianteDatos datos) {
        Estudiante e = id == null ? new Estudiante() : estudiante(id);
        e.setNombreCompleto(datos.nombreCompleto());
        e.setCorreo(datos.correo());
        e.setFechaNacimiento(datos.fechaNacimiento());
        e.setGrupo(grupo(datos.idGrupo()));
        validar(e);
        estudiantes.findByCorreo(e.getCorreo()).filter(otro -> !otro.getId().equals(id)).ifPresent(otro -> {
            throw new Conflicto("El correo " + e.getCorreo() + " ya pertenece a otro estudiante.");
        });
        return estudiantes.save(e);
    }

    @Transactional
    public void eliminarEstudiante(Long id) {
        estudiante(id);
        if (intentos.existsByEstudianteId(id)) {
            throw new Conflicto("No se puede eliminar: el estudiante tiene intentos registrados.");
        }
        estudiantes.deleteById(id);
    }

    /* ------------------------------ lecciones ------------------------------ */

    public List<Leccion> listarLecciones(String idioma, String nivel) {
        return idioma != null && nivel != null
                ? lecciones.findByIdiomaAndNivelOrderByUnidadAscCodigoAsc(idioma, nivel)
                : lecciones.findAllByOrderByIdiomaAscNivelAscUnidadAscCodigoAsc();
    }

    public Leccion leccion(Long id) {
        return lecciones.findById(id).orElseThrow(() -> new NoEncontrado("No existe la lección " + id + "."));
    }

    @Transactional
    public Leccion guardarLeccion(Long id, Leccion datos) {
        if (id != null) {
            leccion(id);
        }
        lecciones.findByCodigo(datos.getCodigo()).filter(l -> !l.getId().equals(id)).ifPresent(l -> {
            throw new Conflicto("Ya existe una lección con el código " + datos.getCodigo() + ".");
        });
        datos.setId(id);
        return lecciones.save(datos);
    }

    @Transactional
    public void eliminarLeccion(Long id) {
        leccion(id);
        if (intentos.existsByLeccionId(id)) {
            throw new Conflicto("No se puede eliminar: la lección ya tiene intentos de estudiantes.");
        }
        lecciones.deleteById(id);
    }

    /* --------------------------- intentos y progreso --------------------------- */

    public List<Intento> intentosDe(Long idEstudiante) {
        estudiante(idEstudiante);
        return intentos.findByEstudianteIdOrderByFechaDesc(idEstudiante);
    }

    @Transactional
    public Intento registrarIntento(IntentoDatos datos) {
        Intento i = new Intento();
        i.setEstudiante(estudiante(datos.idEstudiante()));
        i.setLeccion(leccion(datos.idLeccion()));
        i.setFecha(datos.fecha());
        i.setPuntaje(datos.puntaje());
        i.setSegundos(datos.segundos());
        return intentos.save(i);
    }

    /** Progreso: mejor intento por lección; el XP solo cuenta lecciones aprobadas (70 o más). */
    public Map<String, Object> progresoDe(Long idEstudiante) {
        Estudiante e = estudiante(idEstudiante);
        List<Intento> lista = intentos.findByEstudianteIdOrderByFechaDesc(idEstudiante);
        Map<Long, Intento> mejor = lista.stream().collect(Collectors.toMap(i -> i.getLeccion().getId(),
                Function.identity(), (a, b) -> a.getPuntaje() >= b.getPuntaje() ? a : b));
        long aprobadas = mejor.values().stream().filter(Intento::isAprobado).count();
        int xp = mejor.values().stream().filter(Intento::isAprobado).mapToInt(i -> i.getLeccion().getXp()).sum();
        double promedio = lista.stream().mapToInt(Intento::getPuntaje).average().orElse(0);
        return Map.of("idEstudiante", e.getId(), "nombre", e.getNombreCompleto(), "grupo", e.getGrupo().getNombre(),
                "intentos", lista.size(), "leccionesAprobadas", aprobadas, "xpGanado", xp,
                "promedio", Math.round(promedio * 10) / 10.0);
    }

    public List<Map<String, Object>> progresoGrupo(Long idGrupo) {
        return listarEstudiantes(idGrupo).stream().map(e -> progresoDe(e.getId())).toList();
    }

    private void validar(Object objeto) {
        var errores = validador.validate(objeto);
        if (!errores.isEmpty()) {
            throw new ConstraintViolationException(errores);
        }
    }
}
