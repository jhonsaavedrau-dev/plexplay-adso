package co.plexplay.docente.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.plexplay.docente.conexion.ConexionBD;
import co.plexplay.docente.dao.EstudianteDaoJdbc;
import co.plexplay.docente.dao.GrupoDaoJdbc;
import co.plexplay.docente.modelo.Estudiante;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del CRUD y de las validaciones con una base H2 en memoria. */
class EstudianteServicioTest {

    private EstudianteServicio servicio;
    private EstudianteDaoJdbc dao;

    @BeforeEach
    void prepararBase() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        ConexionBD conexion = new ConexionBD(url, "sa", "");
        conexion.inicializarEsquema();
        dao = new EstudianteDaoJdbc(conexion);
        servicio = new EstudianteServicio(dao, new GrupoDaoJdbc(conexion));
    }

    private static Estudiante valido() {
        return new Estudiante(1, "María José Ortega", "maria.ortega@ejemplo.co", LocalDate.of(2004, 5, 20), 100, 3);
    }

    @Test
    @DisplayName("Inserta y consulta un estudiante")
    void insertaYConsulta() throws Exception {
        int id = servicio.registrar(valido());
        Estudiante leido = servicio.consultar(id).orElseThrow();
        assertEquals("María José Ortega", leido.getNombreCompleto());
        assertEquals(5, servicio.listar().size());
    }

    @Test
    @DisplayName("Actualiza el XP de un estudiante")
    void actualiza() throws Exception {
        Estudiante e = servicio.consultar(1).orElseThrow();
        e.setXpTotal(2000);
        servicio.actualizar(e);
        assertEquals(2000, servicio.consultar(1).orElseThrow().getXpTotal());
    }

    @Test
    @DisplayName("Elimina un estudiante")
    void elimina() throws Exception {
        servicio.eliminar(2);
        assertFalse(servicio.consultar(2).isPresent());
    }

    @Test
    @DisplayName("Rechaza un correo repetido")
    void correoRepetido() throws Exception {
        servicio.registrar(valido());
        ValidacionException ex = assertThrows(ValidacionException.class, () -> servicio.registrar(valido()));
        assertTrue(ex.getMessage().contains("Ya existe"));
    }

    @Test
    @DisplayName("Rechaza nombres con números o símbolos")
    void nombreInvalido() {
        Estudiante e = valido();
        e.setNombreCompleto("Mar1a <script>");
        assertThrows(ValidacionException.class, () -> servicio.registrar(e));
    }

    @Test
    @DisplayName("Rechaza fechas futuras y edades fuera de rango")
    void fechas() {
        Estudiante futuro = valido();
        futuro.setFechaNacimiento(LocalDate.now().plusDays(1));
        assertThrows(ValidacionException.class, () -> servicio.registrar(futuro));
        Estudiante nino = valido();
        nino.setFechaNacimiento(LocalDate.now().minusYears(8));
        assertThrows(ValidacionException.class, () -> servicio.registrar(nino));
    }

    @Test
    @DisplayName("Rechaza XP negativo y grupos que no existen")
    void numerosYGrupo() {
        Estudiante negativo = valido();
        negativo.setXpTotal(-5);
        assertThrows(ValidacionException.class, () -> servicio.registrar(negativo));
        Estudiante sinGrupo = valido();
        sinGrupo.setIdGrupo(99);
        assertThrows(ValidacionException.class, () -> servicio.registrar(sinGrupo));
    }

    @Test
    @DisplayName("Un intento de inyección SQL se guarda como texto y no borra nada")
    void inyeccionSql() throws Exception {
        assertFalse(dao.buscarPorCorreo("x' OR '1'='1").isPresent());
        assertFalse(dao.buscarPorCorreo("'; DROP TABLE estudiante; --").isPresent());
        assertEquals(4, servicio.listar().size());
    }
}
