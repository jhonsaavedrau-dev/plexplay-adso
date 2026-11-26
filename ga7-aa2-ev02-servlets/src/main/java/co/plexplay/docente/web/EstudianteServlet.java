package co.plexplay.docente.web;

import co.plexplay.docente.dao.GrupoDaoJdbc;
import co.plexplay.docente.modelo.Estudiante;
import co.plexplay.docente.servicio.EstudianteServicio;
import co.plexplay.docente.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/**
 * Gestión de estudiantes del panel docente.
 * <ul>
 *   <li>GET /estudiantes: lista, con filtros opcionales ?grupo= y ?q=</li>
 *   <li>GET /estudiantes?accion=nuevo | editar&amp;id=: muestra el formulario</li>
 *   <li>POST /estudiantes accion=guardar: inserta o actualiza</li>
 *   <li>POST /estudiantes accion=eliminar: elimina</li>
 * </ul>
 * Después de cada POST se redirige con GET (patrón Post/Redirect/Get) para que
 * recargar la página no repita la operación.
 */
@WebServlet("/estudiantes")
public class EstudianteServlet extends HttpServlet {

    private EstudianteServicio servicio() {
        return (EstudianteServicio) getServletContext().getAttribute(Contexto.SERVICIO_ESTUDIANTES);
    }

    private GrupoDaoJdbc grupos() {
        return (GrupoDaoJdbc) getServletContext().getAttribute(Contexto.DAO_GRUPOS);
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            peticion.setAttribute("grupos", grupos().listarTodos());
            String accion = peticion.getParameter("accion");
            if ("nuevo".equals(accion) || "editar".equals(accion)) {
                Estudiante estudiante = new Estudiante();
                if ("editar".equals(accion)) {
                    int id = entero(peticion.getParameter("id"), "id");
                    estudiante = servicio().consultar(id)
                            .orElseThrow(() -> new ValidacionException("No existe el estudiante con id " + id + "."));
                }
                peticion.setAttribute("estudiante", estudiante);
                peticion.getRequestDispatcher("/WEB-INF/vistas/formulario.jsp").forward(peticion, respuesta);
                return;
            }
            mostrarLista(peticion, respuesta);
        } catch (ValidacionException e) {
            mensaje(peticion, "error", e.getMessage());
            respuesta.sendRedirect(peticion.getContextPath() + "/estudiantes");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void mostrarLista(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException, ValidacionException {
        String grupo = peticion.getParameter("grupo");
        String busqueda = peticion.getParameter("q") == null ? "" : peticion.getParameter("q").trim();
        List<Estudiante> lista = (grupo == null || grupo.isBlank())
                ? servicio().listar()
                : servicio().listarPorGrupo(entero(grupo, "grupo"));
        if (!busqueda.isEmpty()) {
            String b = busqueda.toLowerCase(Locale.ROOT);
            lista = lista.stream()
                    .filter(e -> e.getNombreCompleto().toLowerCase(Locale.ROOT).contains(b)
                            || e.getCorreo().contains(b))
                    .toList();
        }
        peticion.setAttribute("estudiantes", lista);
        peticion.setAttribute("grupoSeleccionado", grupo == null ? "" : grupo);
        peticion.setAttribute("busqueda", busqueda);
        // El mensaje de la operación anterior se muestra una sola vez
        HttpSession sesion = peticion.getSession();
        peticion.setAttribute("aviso", sesion.getAttribute("aviso"));
        peticion.setAttribute("tipoAviso", sesion.getAttribute("tipoAviso"));
        sesion.removeAttribute("aviso");
        sesion.removeAttribute("tipoAviso");
        peticion.getRequestDispatcher("/WEB-INF/vistas/estudiantes.jsp").forward(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setCharacterEncoding("UTF-8");
        // Protección CSRF: el formulario debe traer el token de la sesión
        Object token = peticion.getSession().getAttribute("tokenCsrf");
        if (token == null || !token.equals(peticion.getParameter("csrf"))) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario vencido. Vuelve a cargar la página.");
            return;
        }
        String accion = peticion.getParameter("accion");
        Estudiante estudiante = null;
        try {
            if ("eliminar".equals(accion)) {
                int id = entero(peticion.getParameter("id"), "id");
                servicio().eliminar(id);
                mensaje(peticion, "exito", "Estudiante " + id + " eliminado.");
            } else {
                estudiante = new Estudiante();
                leerFormulario(peticion, estudiante);
                if (estudiante.getIdEstudiante() == 0) {
                    int id = servicio().registrar(estudiante);
                    mensaje(peticion, "exito", "Estudiante registrado con id " + id + ".");
                } else {
                    servicio().actualizar(estudiante);
                    mensaje(peticion, "exito", "Datos de " + estudiante.getNombreCompleto() + " actualizados.");
                }
            }
            respuesta.sendRedirect(peticion.getContextPath() + "/estudiantes");
        } catch (ValidacionException e) {
            if (estudiante == null) {
                mensaje(peticion, "error", e.getMessage());
                respuesta.sendRedirect(peticion.getContextPath() + "/estudiantes");
                return;
            }
            // Se vuelve a mostrar el formulario con lo que escribió el docente y el error
            try {
                peticion.setAttribute("grupos", grupos().listarTodos());
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            peticion.setAttribute("estudiante", estudiante);
            peticion.setAttribute("error", e.getMessage());
            peticion.getRequestDispatcher("/WEB-INF/vistas/formulario.jsp").forward(peticion, respuesta);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /**
     * Pasa los campos del formulario al estudiante, validando los tipos. Los
     * textos se copian primero para que, si un número viene mal, el formulario
     * se vuelva a mostrar con lo que el docente ya había escrito.
     */
    private void leerFormulario(HttpServletRequest p, Estudiante e) throws ValidacionException {
        e.setNombreCompleto(p.getParameter("nombreCompleto"));
        e.setCorreo(p.getParameter("correo"));
        String id = p.getParameter("idEstudiante");
        e.setIdEstudiante(id == null || id.isBlank() ? 0 : entero(id, "id"));
        e.setIdGrupo(entero(p.getParameter("idGrupo"), "grupo"));
        e.setXpTotal(entero(p.getParameter("xpTotal"), "XP"));
        e.setRachaDias(entero(p.getParameter("rachaDias"), "racha"));
        String fecha = p.getParameter("fechaNacimiento");
        try {
            e.setFechaNacimiento(fecha == null || fecha.isBlank() ? null : LocalDate.parse(fecha));
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("La fecha «" + fecha + "» no es válida. Usa el formato AAAA-MM-DD.");
        }
    }

    private static int entero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException ex) {
            throw new ValidacionException("El campo " + campo + " debe ser un número entero.");
        }
    }

    private static void mensaje(HttpServletRequest peticion, String tipo, String texto) {
        peticion.getSession().setAttribute("aviso", texto);
        peticion.getSession().setAttribute("tipoAviso", tipo);
    }
}
