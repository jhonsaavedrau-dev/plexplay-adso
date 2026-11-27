package co.plexplay.docente;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import co.plexplay.docente.datos.ConvertidorJson;
import co.plexplay.docente.modelo.Modelos.Estudiante;
import co.plexplay.docente.modelo.Modelos.Progreso;
import co.plexplay.docente.util.Validaciones;
import java.time.LocalDate;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

/** Pruebas unitarias de las capas de datos y utilidades (sin emulador). */
public class PruebasUnitarias {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 27);

    @Test
    public void validaNombre() {
        assertNull(Validaciones.nombre("Laura Méndez"));
        assertNotNull(Validaciones.nombre("Laura"));
        assertNotNull(Validaciones.nombre("Ju4n Pérez"));
        assertNotNull(Validaciones.nombre("ab"));
    }

    @Test
    public void validaCorreo() {
        assertNull(Validaciones.correo("laura@ejemplo.co"));
        assertNotNull(Validaciones.correo("laura@"));
        assertNotNull(Validaciones.correo(""));
    }

    @Test
    public void validaFecha() {
        assertNull(Validaciones.fechaNacimiento("2004-03-12", HOY));
        assertNotNull(Validaciones.fechaNacimiento("2030-01-01", HOY));
        assertNotNull(Validaciones.fechaNacimiento("12/03/2004", HOY));
        assertNotNull(Validaciones.fechaNacimiento("2020-01-01", HOY)); // 6 años
    }

    @Test
    public void conviertEstudiantes() throws Exception {
        JSONArray json = new JSONArray("[{\"id\":1,\"nombreCompleto\":\"Laura Méndez Ruiz\",\"correo\":\"laura@ejemplo.co\","
                + "\"fechaNacimiento\":\"2004-03-12\",\"grupo\":{\"id\":1,\"nombre\":\"Francés A1 - Grupo 1\"}}]");
        List<Estudiante> lista = ConvertidorJson.estudiantes(json);
        assertEquals(1, lista.size());
        assertEquals("Francés A1 - Grupo 1", lista.get(0).grupo);
    }

    @Test
    public void conviertProgreso() throws Exception {
        Progreso p = ConvertidorJson.progreso(new JSONObject("{\"nombre\":\"Laura\",\"grupo\":\"G1\",\"intentos\":3,"
                + "\"leccionesAprobadas\":2,\"xpGanado\":35,\"promedio\":80.3}"));
        assertEquals(35, p.xpGanado);
        assertEquals(80.3, p.promedio, 0.001);
    }

    @Test
    public void armaMensajeDeErroresPorCampo() throws Exception {
        String texto = ConvertidorJson.erroresDeCampos(new JSONObject(
                "{\"exito\":false,\"mensaje\":\"Hay datos inválidos\",\"datos\":{\"correo\":\"El correo no tiene un formato válido.\"}}"));
        assertTrue(texto.contains("correo no tiene un formato"));
    }
}
