package co.plexplay.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Pruebas de los servicios de la API del panel docente. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiTest {

    @Autowired MockMvc mvc;
    private String token;

    @BeforeEach
    void iniciarSesion() throws Exception {
        mvc.perform(json(post("/api/auth/registro"), "{\"usuario\":\"profe.laura\",\"nombre\":\"Laura Gómez\",\"clave\":\"Frances2026\"}"))
                .andExpect(status().isCreated());
        String cuerpo = mvc.perform(json(post("/api/auth/login"), "{\"usuario\":\"profe.laura\",\"clave\":\"Frances2026\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(cuerpo, "$.datos.token");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder p, String cuerpo) {
        return p.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    private MockHttpServletRequestBuilder con(MockHttpServletRequestBuilder p) {
        return p.header("Authorization", "Bearer " + token);
    }

    @Test
    @DisplayName("Sin token o con token falso responde 401")
    void sinToken() throws Exception {
        mvc.perform(get("/api/estudiantes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/estudiantes").header("Authorization", "Bearer falso")).andExpect(status().isUnauthorized());
        mvc.perform(con(get("/api/auth/yo"))).andExpect(jsonPath("$.datos.usuario").value("profe.laura"));
    }

    @Test
    @DisplayName("Al cerrar sesión el token deja de servir")
    void salir() throws Exception {
        mvc.perform(con(post("/api/auth/salir"))).andExpect(status().isOk());
        mvc.perform(con(get("/api/grupos"))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CRUD de grupos con conflicto al repetir nombre o borrar con estudiantes")
    void grupos() throws Exception {
        mvc.perform(con(get("/api/grupos"))).andExpect(jsonPath("$.datos.length()").value(3));
        mvc.perform(con(json(post("/api/grupos"), "{\"nombre\":\"Francés A2 - Grupo 3\",\"idioma\":\"fr\",\"nivel\":\"A2\"}")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.datos.id").value(4));
        mvc.perform(con(json(put("/api/grupos/4"), "{\"nombre\":\"Francés A2 - Grupo 4\",\"idioma\":\"fr\",\"nivel\":\"A2\"}")))
                .andExpect(jsonPath("$.datos.nombre").value("Francés A2 - Grupo 4"));
        mvc.perform(con(json(post("/api/grupos"), "{\"nombre\":\"francés a1 - grupo 1\",\"idioma\":\"fr\",\"nivel\":\"A1\"}")))
                .andExpect(status().isConflict());
        mvc.perform(con(delete("/api/grupos/1"))).andExpect(status().isConflict());
        mvc.perform(con(delete("/api/grupos/4"))).andExpect(status().isOk());
        mvc.perform(con(get("/api/grupos/4"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Estudiantes: crear, validar, filtrar por grupo y actualizar")
    void estudiantes() throws Exception {
        mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Valentina Ríos Peña\",\"correo\":\"Valentina.Rios@Ejemplo.co\",\"fechaNacimiento\":\"2003-09-14\",\"idGrupo\":1}")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.datos.correo").value("valentina.rios@ejemplo.co"));
        mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Ju4n\",\"correo\":\"juan@\",\"fechaNacimiento\":\"2030-01-01\",\"idGrupo\":1}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.datos.nombreCompleto").exists())
                .andExpect(jsonPath("$.datos.correo").exists())
                .andExpect(jsonPath("$.datos.fechaNacimiento").exists());
        // DEF-002 (GA9): un correo sin extensión de dominio también se rechaza
        mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Mateo Suárez Gil\",\"correo\":\"mateo@correo\",\"fechaNacimiento\":\"2004-05-01\",\"idGrupo\":1}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.datos.correo").exists());
        mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Otro Nombre\",\"correo\":\"laura.mendez@ejemplo.co\",\"fechaNacimiento\":\"2003-01-01\",\"idGrupo\":1}")))
                .andExpect(status().isConflict());
        mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Otro Nombre\",\"correo\":\"otro@ejemplo.co\",\"fechaNacimiento\":\"14/09/2003\",\"idGrupo\":1}")))
                .andExpect(status().isBadRequest());
        mvc.perform(con(get("/api/estudiantes").param("grupo", "1"))).andExpect(jsonPath("$.datos.length()").value(3));
        mvc.perform(con(json(put("/api/estudiantes/4"),
                        "{\"nombreCompleto\":\"Kevin Rozo Parada\",\"correo\":\"kevin.rozo@ejemplo.co\",\"fechaNacimiento\":\"2005-01-30\",\"idGrupo\":1}")))
                .andExpect(jsonPath("$.datos.grupo.id").value(1));
        mvc.perform(con(delete("/api/estudiantes/1"))).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Lecciones: crear, filtrar y validar el código")
    void lecciones() throws Exception {
        mvc.perform(con(get("/api/lecciones").param("idioma", "fr").param("nivel", "A1")))
                .andExpect(jsonPath("$.datos.length()").value(3));
        mvc.perform(con(json(post("/api/lecciones"),
                        "{\"codigo\":\"A1 Colores!\",\"titulo\":\"Los colores\",\"idioma\":\"fr\",\"nivel\":\"A1\",\"unidad\":2,\"minutosEstimados\":10,\"xp\":15}")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.datos.codigo").exists());
        mvc.perform(con(json(post("/api/lecciones"),
                        "{\"codigo\":\"a1-couleurs\",\"titulo\":\"Los colores\",\"idioma\":\"fr\",\"nivel\":\"A1\",\"unidad\":2,\"minutosEstimados\":10,\"xp\":15}")))
                .andExpect(status().isCreated());
        mvc.perform(con(delete("/api/lecciones/1"))).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Intentos y progreso")
    void progreso() throws Exception {
        mvc.perform(con(get("/api/estudiantes/1/progreso")))
                .andExpect(jsonPath("$.datos.leccionesAprobadas").value(2))
                .andExpect(jsonPath("$.datos.xpGanado").value(35))
                .andExpect(jsonPath("$.datos.promedio").value(80.3));
        mvc.perform(con(json(post("/api/intentos"),
                        "{\"idEstudiante\":2,\"idLeccion\":1,\"fecha\":\"2026-11-25\",\"puntaje\":84,\"segundos\":620}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Intento registrado: lección aprobada."));
        mvc.perform(con(json(post("/api/intentos"),
                        "{\"idEstudiante\":2,\"idLeccion\":1,\"fecha\":\"2099-01-01\",\"puntaje\":130,\"segundos\":5}")))
                .andExpect(status().isBadRequest());
        mvc.perform(con(json(post("/api/intentos"),
                        "{\"idEstudiante\":99,\"idLeccion\":1,\"fecha\":\"2026-11-25\",\"puntaje\":84,\"segundos\":620}")))
                .andExpect(status().isNotFound());
        mvc.perform(con(get("/api/grupos/1/progreso"))).andExpect(jsonPath("$.datos.length()").value(2));
    }
}
