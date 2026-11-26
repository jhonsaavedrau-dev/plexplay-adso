package co.plexplay.docente.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Solo deja entrar a la gestión de estudiantes a un docente con sesión iniciada. */
@WebFilter("/estudiantes")
public class SesionFiltro implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest peticion = (HttpServletRequest) req;
        HttpServletResponse respuesta = (HttpServletResponse) res;
        HttpSession sesion = peticion.getSession(false);
        if (sesion == null || sesion.getAttribute("docente") == null) {
            respuesta.sendRedirect(peticion.getContextPath() + "/login");
            return;
        }
        cadena.doFilter(req, res);
    }
}
