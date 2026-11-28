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

/**
 * GA11 (ajuste del proceso): casos límite que no cubrían las pruebas de la guía 7.
 * Se agregaron porque JaCoCo mostró solo 56 % de cobertura de ramas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CasosLimiteTest {

    private static final String REGISTRO = "{\"usuario\":\"profe.andres\",\"nombre\":\"Andrés Ruiz\",\"clave\":\"Ingles2026\"}";

    @Autowired MockMvc mvc;
    private String token;

    @BeforeEach
    void iniciarSesion() throws Exception {
        mvc.perform(json(post("/api/auth/registro"), REGISTRO)).andExpect(status().isCreated());
        token = entrar("profe.andres", "Ingles2026");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder p, String cuerpo) {
        return p.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    private MockHttpServletRequestBuilder con(MockHttpServletRequestBuilder p) {
        return p.header("Authorization", "Bearer " + token);
    }

    private String entrar(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(json(post("/api/auth/login"), "{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.datos.token");
    }

    @Test
    @DisplayName("No permite registrar dos veces el mismo usuario aunque cambien las mayúsculas; rechaza espacios")
    void registroRepetido() throws Exception {
        mvc.perform(json(post("/api/auth/registro"), "{\"usuario\":\"PROFE.Andres\",\"nombre\":\"Otro docente\",\"clave\":\"Ingles2026\"}"))
                .andExpect(status().isConflict());
        mvc.perform(json(post("/api/auth/registro"), "{\"usuario\":\"profe andres\",\"nombre\":\"Otro docente\",\"clave\":\"Ingles2026\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.datos.usuario").exists());
    }

    @Test
    @DisplayName("Usuario inexistente: 401 sin revelar si el usuario existe")
    void usuarioInexistente() throws Exception {
        mvc.perform(json(post("/api/auth/login"), "{\"usuario\":\"nadie\",\"clave\":\"Ingles2026\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Error en la autenticación: usuario o contraseña incorrectos."));
    }

    @Test
    @DisplayName("Cinco claves erradas bloquean la cuenta (423) incluso con la clave correcta")
    void bloqueoPorIntentos() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(json(post("/api/auth/login"), "{\"usuario\":\"profe.andres\",\"clave\":\"mala" + i + "\"}"))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(json(post("/api/auth/login"), "{\"usuario\":\"profe.andres\",\"clave\":\"Ingles2026\"}"))
                .andExpect(status().isLocked());
    }

    @Test
    @DisplayName("Encabezado Authorization mal formado responde 401")
    void encabezadoMalFormado() throws Exception {
        mvc.perform(get("/api/grupos").header("Authorization", token)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/grupos").header("Authorization", "Bearer ")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Consultas por id y 404 cuando no existe")
    void consultasPorId() throws Exception {
        mvc.perform(con(get("/api/grupos/1"))).andExpect(jsonPath("$.datos.nombre").value("Francés A1 - Grupo 1"));
        mvc.perform(con(get("/api/estudiantes/2"))).andExpect(jsonPath("$.datos.correo").value("andres.pabon@ejemplo.co"));
        mvc.perform(con(get("/api/lecciones/4"))).andExpect(jsonPath("$.datos.codigo").value("b1-subjonctif"));
        mvc.perform(con(get("/api/estudiantes/999"))).andExpect(status().isNotFound());
        mvc.perform(con(get("/api/lecciones/999"))).andExpect(status().isNotFound());
        mvc.perform(con(get("/api/estudiantes/999/progreso"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Actualizar y eliminar una lección sin intentos")
    void leccionSinIntentos() throws Exception {
        mvc.perform(con(json(put("/api/lecciones/3"),
                        "{\"codigo\":\"a1-famille\",\"titulo\":\"Presentar a la familia y a los amigos\",\"idioma\":\"fr\",\"nivel\":\"A1\",\"unidad\":2,\"minutosEstimados\":18,\"xp\":30}")))
                .andExpect(jsonPath("$.datos.minutosEstimados").value(18));
        mvc.perform(con(delete("/api/lecciones/3"))).andExpect(status().isOk());
        mvc.perform(con(get("/api/lecciones/3"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Eliminar un estudiante nuevo, sin intentos, sí se permite")
    void eliminarEstudianteSinIntentos() throws Exception {
        String cuerpo = mvc.perform(con(json(post("/api/estudiantes"),
                        "{\"nombreCompleto\":\"Daniela Peña Ortiz\",\"correo\":\"daniela.pena@ejemplo.co\",\"fechaNacimiento\":\"2004-02-10\",\"idGrupo\":2}")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(cuerpo, "$.datos.id");
        mvc.perform(con(delete("/api/estudiantes/" + id))).andExpect(status().isOk());
        mvc.perform(con(get("/api/estudiantes/" + id))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Historial de intentos e intento no aprobado")
    void historialYReprobado() throws Exception {
        mvc.perform(con(get("/api/estudiantes/1/intentos"))).andExpect(jsonPath("$.datos.length()").value(3));
        mvc.perform(con(json(post("/api/intentos"),
                        "{\"idEstudiante\":3,\"idLeccion\":4,\"fecha\":\"2026-11-26\",\"puntaje\":40,\"segundos\":900}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Intento registrado: lección no aprobada."));
        mvc.perform(con(json(post("/api/intentos"),
                        "{\"idEstudiante\":3,\"idLeccion\":999,\"fecha\":\"2026-11-26\",\"puntaje\":40,\"segundos\":900}")))
                .andExpect(status().isNotFound());
    }
}
