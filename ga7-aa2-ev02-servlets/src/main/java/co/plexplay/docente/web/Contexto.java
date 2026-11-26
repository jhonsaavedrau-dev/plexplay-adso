package co.plexplay.docente.web;

import co.plexplay.docente.conexion.ConexionBD;
import co.plexplay.docente.dao.EstudianteDaoJdbc;
import co.plexplay.docente.dao.GrupoDaoJdbc;
import co.plexplay.docente.servicio.DocenteServicio;
import co.plexplay.docente.servicio.EstudianteServicio;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.SQLException;

/**
 * Al iniciar la aplicación crea la base de datos y deja los servicios en el
 * contexto para que los servlets los compartan.
 */
@WebListener
public class Contexto implements ServletContextListener {

    public static final String SERVICIO_ESTUDIANTES = "servicioEstudiantes";
    public static final String SERVICIO_DOCENTES = "servicioDocentes";
    public static final String DAO_GRUPOS = "daoGrupos";

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try {
            ConexionBD conexion = new ConexionBD();
            conexion.inicializarEsquema();
            GrupoDaoJdbc grupos = new GrupoDaoJdbc(conexion);
            DocenteServicio docentes = new DocenteServicio(conexion);
            docentes.crearDocenteDemoSiNoExiste();
            evento.getServletContext().setAttribute(SERVICIO_ESTUDIANTES,
                    new EstudianteServicio(new EstudianteDaoJdbc(conexion), grupos));
            evento.getServletContext().setAttribute(SERVICIO_DOCENTES, docentes);
            evento.getServletContext().setAttribute(DAO_GRUPOS, grupos);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo preparar la base de datos", e);
        }
    }
}
