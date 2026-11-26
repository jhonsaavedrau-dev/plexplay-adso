package co.plexplay.docente.web;

import co.plexplay.docente.servicio.DocenteServicio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/**
 * Inicio de sesión del docente.
 * GET muestra el formulario; POST valida el correo y la contraseña.
 */
@WebServlet(urlPatterns = {"/login", ""})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (peticion.getSession(false) != null && peticion.getSession(false).getAttribute("docente") != null) {
            respuesta.sendRedirect(peticion.getContextPath() + "/estudiantes");
            return;
        }
        peticion.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setCharacterEncoding("UTF-8");
        String correo = peticion.getParameter("correo");
        String clave = peticion.getParameter("clave");
        DocenteServicio servicio = (DocenteServicio) getServletContext().getAttribute(Contexto.SERVICIO_DOCENTES);
        try {
            Optional<String> nombre = servicio.autenticar(correo, clave);
            if (nombre.isEmpty()) {
                peticion.setAttribute("error", "El correo o la contraseña no son correctos.");
                peticion.setAttribute("correo", correo);
                peticion.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(peticion, respuesta);
                return;
            }
            // Se cambia el identificador de sesión al autenticar (evita fijación de sesión)
            HttpSession anterior = peticion.getSession(false);
            if (anterior != null) {
                anterior.invalidate();
            }
            HttpSession sesion = peticion.getSession(true);
            sesion.setAttribute("docente", nombre.get());
            sesion.setAttribute("tokenCsrf", UUID.randomUUID().toString());
            respuesta.sendRedirect(peticion.getContextPath() + "/estudiantes");
        } catch (SQLException e) {
            throw new ServletException("Error al autenticar", e);
        }
    }
}
