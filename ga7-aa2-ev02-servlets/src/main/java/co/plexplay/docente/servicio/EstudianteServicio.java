package co.plexplay.docente.servicio;

import co.plexplay.docente.dao.EstudianteDao;
import co.plexplay.docente.dao.GrupoDaoJdbc;
import co.plexplay.docente.modelo.Estudiante;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Reglas del negocio para la gestión de estudiantes. Valida los datos antes
 * de llegar a la base de datos y traduce los casos de error a mensajes claros.
 */
public class EstudianteServicio {

    /** Letras (con tildes y ñ), espacios, apóstrofos y guiones; de 3 a 80 caracteres. */
    private static final Pattern PATRON_NOMBRE = Pattern.compile("^[\\p{L}][\\p{L} '\\-]{2,79}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");
    private static final int EDAD_MINIMA = 14;
    private static final int XP_MAXIMO = 1_000_000;

    private final EstudianteDao estudianteDao;
    private final GrupoDaoJdbc grupoDao;

    public EstudianteServicio(EstudianteDao estudianteDao, GrupoDaoJdbc grupoDao) {
        this.estudianteDao = estudianteDao;
        this.grupoDao = grupoDao;
    }

    /** Valida y registra un estudiante nuevo; devuelve su identificador. */
    public int registrar(Estudiante estudiante) throws ValidacionException, SQLException {
        validar(estudiante);
        if (estudianteDao.buscarPorCorreo(estudiante.getCorreo()).isPresent()) {
            throw new ValidacionException("Ya existe un estudiante con el correo " + estudiante.getCorreo() + ".");
        }
        return estudianteDao.insertar(estudiante);
    }

    public Optional<Estudiante> consultar(int idEstudiante) throws SQLException {
        return estudianteDao.buscarPorId(idEstudiante);
    }

    public List<Estudiante> listar() throws SQLException {
        return estudianteDao.listarTodos();
    }

    public List<Estudiante> listarPorGrupo(int idGrupo) throws SQLException {
        return estudianteDao.listarPorGrupo(idGrupo);
    }

    /** Valida y actualiza un estudiante existente. */
    public void actualizar(Estudiante estudiante) throws ValidacionException, SQLException {
        validar(estudiante);
        Optional<Estudiante> conMismoCorreo = estudianteDao.buscarPorCorreo(estudiante.getCorreo());
        if (conMismoCorreo.isPresent() && conMismoCorreo.get().getIdEstudiante() != estudiante.getIdEstudiante()) {
            throw new ValidacionException("El correo " + estudiante.getCorreo() + " ya pertenece a otro estudiante.");
        }
        if (!estudianteDao.actualizar(estudiante)) {
            throw new ValidacionException("No existe el estudiante con id " + estudiante.getIdEstudiante() + ".");
        }
    }

    /** Elimina un estudiante por su identificador. */
    public void eliminar(int idEstudiante) throws ValidacionException, SQLException {
        if (!estudianteDao.eliminar(idEstudiante)) {
            throw new ValidacionException("No existe el estudiante con id " + idEstudiante + ".");
        }
    }

    /** Aplica todas las reglas de validación a un estudiante. */
    void validar(Estudiante e) throws ValidacionException, SQLException {
        String nombre = e.getNombreCompleto() == null ? "" : e.getNombreCompleto().trim();
        if (!PATRON_NOMBRE.matcher(nombre).matches()) {
            throw new ValidacionException("El nombre debe tener entre 3 y 80 caracteres y solo letras, espacios, apóstrofos o guiones.");
        }
        if (nombre.split("\\s+").length < 2) {
            throw new ValidacionException("Escribe el nombre y al menos un apellido.");
        }
        e.setNombreCompleto(nombre);

        String correo = e.getCorreo() == null ? "" : e.getCorreo().trim().toLowerCase();
        if (correo.length() > 100 || !PATRON_CORREO.matcher(correo).matches()) {
            throw new ValidacionException("El correo no tiene un formato válido (ejemplo: nombre@dominio.co).");
        }
        e.setCorreo(correo);

        LocalDate nacimiento = e.getFechaNacimiento();
        if (nacimiento == null) {
            throw new ValidacionException("La fecha de nacimiento es obligatoria.");
        }
        if (nacimiento.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de nacimiento no puede estar en el futuro.");
        }
        int edad = Period.between(nacimiento, LocalDate.now()).getYears();
        if (edad < EDAD_MINIMA || edad > 100) {
            throw new ValidacionException("La edad debe estar entre " + EDAD_MINIMA + " y 100 años (tiene " + edad + ").");
        }

        if (e.getXpTotal() < 0 || e.getXpTotal() > XP_MAXIMO) {
            throw new ValidacionException("El XP debe estar entre 0 y " + XP_MAXIMO + ".");
        }
        if (e.getRachaDias() < 0 || e.getRachaDias() > 3650) {
            throw new ValidacionException("La racha debe estar entre 0 y 3650 días.");
        }
        if (!grupoDao.existe(e.getIdGrupo())) {
            throw new ValidacionException("El grupo " + e.getIdGrupo() + " no existe.");
        }
    }
}
