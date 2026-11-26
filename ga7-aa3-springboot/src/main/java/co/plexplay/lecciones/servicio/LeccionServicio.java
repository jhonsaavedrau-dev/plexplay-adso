package co.plexplay.lecciones.servicio;

import co.plexplay.lecciones.modelo.Leccion;
import co.plexplay.lecciones.repositorio.IntentoRepositorio;
import co.plexplay.lecciones.repositorio.LeccionRepositorio;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas del negocio de las lecciones (HU-05 y HU-06). */
@Service
public class LeccionServicio {

    private final LeccionRepositorio lecciones;
    private final IntentoRepositorio intentos;

    public LeccionServicio(LeccionRepositorio lecciones, IntentoRepositorio intentos) {
        this.lecciones = lecciones;
        this.intentos = intentos;
    }

    public List<Leccion> listar() {
        return lecciones.findAllByOrderByIdiomaAscNivelAscUnidadAscCodigoAsc();
    }

    public Optional<Leccion> buscar(Long id) {
        return lecciones.findById(id);
    }

    /** Indica si el código ya lo usa otra lección distinta a la que se edita. */
    public boolean codigoRepetido(Leccion leccion) {
        return lecciones.findByCodigo(leccion.getCodigo())
                .filter(otra -> !otra.getId().equals(leccion.getId()))
                .isPresent();
    }

    @Transactional
    public Leccion guardar(Leccion leccion) {
        return lecciones.save(leccion);
    }

    /**
     * Elimina una lección. No se permite si ya tiene intentos registrados,
     * para no perder el historial de los estudiantes.
     */
    @Transactional
    public void eliminar(Long id) {
        if (intentos.existsByLeccionId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la lección ya tiene intentos de estudiantes.");
        }
        lecciones.deleteById(id);
    }
}
