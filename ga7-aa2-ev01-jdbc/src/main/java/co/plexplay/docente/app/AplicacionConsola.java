package co.plexplay.docente.app;

import co.plexplay.docente.conexion.ConexionBD;
import co.plexplay.docente.dao.EstudianteDaoJdbc;
import co.plexplay.docente.dao.GrupoDaoJdbc;
import co.plexplay.docente.modelo.Estudiante;
import co.plexplay.docente.modelo.Grupo;
import co.plexplay.docente.servicio.EstudianteServicio;
import co.plexplay.docente.servicio.ValidacionException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Aplicación de consola del panel docente de PLEX PLAY.
 * Permite insertar, consultar, actualizar y eliminar estudiantes (CRUD).
 */
public class AplicacionConsola {

    private final EstudianteServicio servicio;
    private final GrupoDaoJdbc grupoDao;
    private final Scanner entrada;
    private final PrintStream salida;

    public AplicacionConsola(EstudianteServicio servicio, GrupoDaoJdbc grupoDao, Scanner entrada, PrintStream salida) {
        this.servicio = servicio;
        this.grupoDao = grupoDao;
        this.entrada = entrada;
        this.salida = salida;
    }

    public static void main(String[] args) throws SQLException {
        ConexionBD conexion = new ConexionBD();
        conexion.inicializarEsquema();
        GrupoDaoJdbc grupoDao = new GrupoDaoJdbc(conexion);
        EstudianteServicio servicio = new EstudianteServicio(new EstudianteDaoJdbc(conexion), grupoDao);
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        new AplicacionConsola(servicio, grupoDao, new Scanner(System.in, StandardCharsets.UTF_8), salida).ejecutar();
    }

    /** Muestra el menú hasta que el usuario elige salir. */
    public void ejecutar() {
        salida.println("==============================================");
        salida.println("  PLEX PLAY · Panel docente (módulo JDBC)");
        salida.println("==============================================");
        boolean continuar = true;
        while (continuar && entrada.hasNextLine()) {
            mostrarMenu();
            String opcion = leerLinea();
            try {
                switch (opcion) {
                    case "1" -> listarEstudiantes();
                    case "2" -> listarPorGrupo();
                    case "3" -> consultarEstudiante();
                    case "4" -> registrarEstudiante();
                    case "5" -> actualizarEstudiante();
                    case "6" -> eliminarEstudiante();
                    case "0" -> continuar = false;
                    default -> salida.println("Opción no válida. Escribe un número del 0 al 6.");
                }
            } catch (ValidacionException e) {
                salida.println("✗ " + e.getMessage());
            } catch (SQLException e) {
                salida.println("✗ Error de base de datos: " + e.getMessage());
            }
        }
        salida.println("Hasta pronto.");
    }

    private void mostrarMenu() {
        salida.println();
        salida.println("1. Listar estudiantes        4. Registrar estudiante");
        salida.println("2. Listar por grupo          5. Actualizar estudiante");
        salida.println("3. Consultar por id          6. Eliminar estudiante");
        salida.println("0. Salir");
        salida.print("Opción: ");
    }

    private void listarEstudiantes() throws SQLException {
        List<Estudiante> lista = servicio.listar();
        salida.println("\nID   NOMBRE                       CORREO                         GRUPO      XP      RACHA");
        lista.forEach(salida::println);
        salida.println(lista.size() + " estudiante(s).");
    }

    private void listarPorGrupo() throws SQLException, ValidacionException {
        mostrarGrupos();
        int idGrupo = leerEntero("Id del grupo: ");
        List<Estudiante> lista = servicio.listarPorGrupo(idGrupo);
        lista.forEach(salida::println);
        salida.println(lista.size() + " estudiante(s) en el grupo " + idGrupo + ".");
    }

    private void consultarEstudiante() throws SQLException, ValidacionException {
        int id = leerEntero("Id del estudiante: ");
        Optional<Estudiante> encontrado = servicio.consultar(id);
        salida.println(encontrado.map(Estudiante::toString).orElse("No existe el estudiante con id " + id + "."));
    }

    private void registrarEstudiante() throws SQLException, ValidacionException {
        mostrarGrupos();
        Estudiante nuevo = new Estudiante();
        nuevo.setIdGrupo(leerEntero("Id del grupo: "));
        nuevo.setNombreCompleto(leerTexto("Nombre completo: "));
        nuevo.setCorreo(leerTexto("Correo: "));
        nuevo.setFechaNacimiento(leerFecha("Fecha de nacimiento (AAAA-MM-DD): "));
        nuevo.setXpTotal(leerEntero("XP inicial: "));
        nuevo.setRachaDias(leerEntero("Racha en días: "));
        int id = servicio.registrar(nuevo);
        salida.println("✓ Estudiante registrado con id " + id + ".");
    }

    private void actualizarEstudiante() throws SQLException, ValidacionException {
        int id = leerEntero("Id del estudiante a actualizar: ");
        Estudiante actual = servicio.consultar(id)
                .orElseThrow(() -> new ValidacionException("No existe el estudiante con id " + id + "."));
        salida.println("Actual: " + actual);
        salida.println("Deja vacío un campo para conservar su valor.");
        String nombre = leerTexto("Nombre completo [" + actual.getNombreCompleto() + "]: ");
        if (!nombre.isEmpty()) actual.setNombreCompleto(nombre);
        String correo = leerTexto("Correo [" + actual.getCorreo() + "]: ");
        if (!correo.isEmpty()) actual.setCorreo(correo);
        String xp = leerTexto("XP [" + actual.getXpTotal() + "]: ");
        if (!xp.isEmpty()) actual.setXpTotal(convertirEntero(xp));
        String racha = leerTexto("Racha [" + actual.getRachaDias() + "]: ");
        if (!racha.isEmpty()) actual.setRachaDias(convertirEntero(racha));
        servicio.actualizar(actual);
        salida.println("✓ Estudiante " + id + " actualizado.");
    }

    private void eliminarEstudiante() throws SQLException, ValidacionException {
        int id = leerEntero("Id del estudiante a eliminar: ");
        String confirma = leerTexto("¿Seguro? Escribe SI para confirmar: ");
        if (!"SI".equalsIgnoreCase(confirma)) {
            salida.println("Eliminación cancelada.");
            return;
        }
        servicio.eliminar(id);
        salida.println("✓ Estudiante " + id + " eliminado.");
    }

    private void mostrarGrupos() throws SQLException {
        salida.println("Grupos disponibles:");
        for (Grupo g : grupoDao.listarTodos()) {
            salida.println("  " + g);
        }
    }

    /* ---------------------------- lectura ---------------------------- */

    private String leerTexto(String mensaje) {
        salida.print(mensaje);
        return entrada.hasNextLine() ? leerLinea() : "";
    }

    /**
     * Lee una línea. Si la entrada no viene de un teclado (por ejemplo, un
     * archivo de prueba), la repite en pantalla para que el registro sea legible.
     */
    private String leerLinea() {
        String linea = entrada.nextLine().trim();
        if (System.console() == null) {
            salida.println(linea);
        }
        return linea;
    }

    private int leerEntero(String mensaje) throws ValidacionException {
        return convertirEntero(leerTexto(mensaje));
    }

    private static int convertirEntero(String texto) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("«" + texto + "» no es un número entero válido.");
        }
    }

    private LocalDate leerFecha(String mensaje) throws ValidacionException {
        String texto = leerTexto(mensaje);
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("«" + texto + "» no es una fecha válida. Usa el formato AAAA-MM-DD.");
        }
    }
}
