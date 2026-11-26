package co.plexplay.lecciones.controlador;

import co.plexplay.lecciones.modelo.Leccion;
import co.plexplay.lecciones.servicio.LeccionServicio;
import co.plexplay.lecciones.servicio.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pantallas de gestión de lecciones (HU-05 registrar, HU-06 editar y eliminar). */
@Controller
@RequestMapping("/lecciones")
public class LeccionControlador {

    private final LeccionServicio servicio;

    public LeccionControlador(LeccionServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("lecciones", servicio.listar());
        return "lecciones/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model modelo) {
        Leccion leccion = new Leccion();
        leccion.setIdioma("fr");
        leccion.setNivel("A1");
        modelo.addAttribute("leccion", leccion);
        return "lecciones/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model modelo, RedirectAttributes redireccion) {
        return servicio.buscar(id).map(leccion -> {
            modelo.addAttribute("leccion", leccion);
            return "lecciones/formulario";
        }).orElseGet(() -> {
            redireccion.addFlashAttribute("error", "La lección " + id + " no existe.");
            return "redirect:/lecciones";
        });
    }

    /** Guarda una lección nueva o editada. Si hay errores vuelve al formulario. */
    @PostMapping
    public String guardar(@Valid @ModelAttribute("leccion") Leccion leccion, BindingResult errores,
                          RedirectAttributes redireccion) {
        if (!errores.hasFieldErrors("codigo") && servicio.codigoRepetido(leccion)) {
            errores.rejectValue("codigo", "repetido", "Ya existe una lección con el código " + leccion.getCodigo() + ".");
        }
        if (errores.hasErrors()) {
            return "lecciones/formulario";
        }
        boolean nueva = leccion.getId() == null;
        servicio.guardar(leccion);
        redireccion.addFlashAttribute("exito", nueva
                ? "Lección «" + leccion.getTitulo() + "» registrada."
                : "Lección «" + leccion.getTitulo() + "» actualizada.");
        return "redirect:/lecciones";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        try {
            servicio.eliminar(id);
            redireccion.addFlashAttribute("exito", "Lección eliminada.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/lecciones";
    }
}
