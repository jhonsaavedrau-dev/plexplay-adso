package co.plexplay.lecciones.controlador;

import co.plexplay.lecciones.modelo.Intento;
import co.plexplay.lecciones.repositorio.EstudianteRepositorio;
import co.plexplay.lecciones.servicio.LeccionServicio;
import co.plexplay.lecciones.servicio.ProgresoServicio;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Registro de intentos (HU-07) y consulta del progreso (HU-08). */
@Controller
public class ProgresoControlador {

    private final ProgresoServicio progreso;
    private final LeccionServicio lecciones;
    private final EstudianteRepositorio estudiantes;

    public ProgresoControlador(ProgresoServicio progreso, LeccionServicio lecciones, EstudianteRepositorio estudiantes) {
        this.progreso = progreso;
        this.lecciones = lecciones;
        this.estudiantes = estudiantes;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/progreso";
    }

    @GetMapping("/progreso")
    public String progresoGeneral(Model modelo) {
        modelo.addAttribute("resumenes", progreso.resumenGeneral());
        modelo.addAttribute("recientes", progreso.recientes());
        return "progreso/general";
    }

    @GetMapping("/progreso/{id}")
    public String progresoEstudiante(@PathVariable Long id, Model modelo, RedirectAttributes redireccion) {
        return estudiantes.findById(id).map(estudiante -> {
            modelo.addAttribute("resumen", progreso.resumenDe(estudiante));
            modelo.addAttribute("intentos", progreso.intentosDe(id));
            return "progreso/estudiante";
        }).orElseGet(() -> {
            redireccion.addFlashAttribute("error", "El estudiante " + id + " no existe.");
            return "redirect:/progreso";
        });
    }

    @GetMapping("/intentos/nuevo")
    public String nuevoIntento(Model modelo) {
        Intento intento = new Intento();
        intento.setFecha(LocalDate.now());
        modelo.addAttribute("intento", intento);
        cargarListas(modelo);
        return "progreso/intento";
    }

    @PostMapping("/intentos")
    public String guardarIntento(@Valid @ModelAttribute("intento") Intento intento, BindingResult errores,
                                 Model modelo, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            cargarListas(modelo);
            return "progreso/intento";
        }
        progreso.registrarIntento(intento);
        redireccion.addFlashAttribute("exito", String.format("Intento registrado: %s sacó %d en «%s»%s.",
                intento.getEstudiante().getNombreCompleto(), intento.getPuntaje(), intento.getLeccion().getTitulo(),
                intento.isAprobado() ? " (aprobada)" : " (no aprobada, necesita 70)"));
        return "redirect:/progreso";
    }

    private void cargarListas(Model modelo) {
        modelo.addAttribute("estudiantes", estudiantes.findAllByOrderByNombreCompletoAsc());
        modelo.addAttribute("lecciones", lecciones.listar());
    }
}
