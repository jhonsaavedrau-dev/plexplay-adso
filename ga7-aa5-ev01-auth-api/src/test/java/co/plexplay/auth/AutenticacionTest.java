package co.plexplay.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Pruebas del servicio web de registro e inicio de sesión. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AutenticacionTest {

    @Autowired MockMvc mvc;

    private ResultActions enviar(String ruta, String json) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private void registrarDocente() throws Exception {
        enviar("/api/auth/registro", "{\"usuario\":\"profe.laura\",\"nombre\":\"Laura Gómez\",\"clave\":\"Frances2026\"}")
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Registro correcto devuelve 201")
    void registro() throws Exception {
        enviar("/api/auth/registro", "{\"usuario\":\"profe.laura\",\"nombre\":\"Laura Gómez\",\"clave\":\"Frances2026\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.datos.usuario").value("profe.laura"));
    }

    @Test
    @DisplayName("Usuario repetido devuelve 409")
    void repetido() throws Exception {
        registrarDocente();
        enviar("/api/auth/registro", "{\"usuario\":\"PROFE.LAURA\",\"nombre\":\"Otra\",\"clave\":\"Frances2026\"}")
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Datos inválidos devuelven 400 con el error de cada campo")
    void invalidos() throws Exception {
        enviar("/api/auth/registro", "{\"usuario\":\"a b\",\"nombre\":\"\",\"clave\":\"corta\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.datos.usuario").exists())
                .andExpect(jsonPath("$.datos.nombre").exists())
                .andExpect(jsonPath("$.datos.clave").exists());
        enviar("/api/auth/login", "{esto no es json").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Login correcto: autenticación satisfactoria")
    void loginCorrecto() throws Exception {
        registrarDocente();
        enviar("/api/auth/login", "{\"usuario\":\"profe.laura\",\"clave\":\"Frances2026\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.startsWith("Autenticación satisfactoria")));
    }

    @Test
    @DisplayName("Login incorrecto: error en la autenticación (401)")
    void loginIncorrecto() throws Exception {
        registrarDocente();
        enviar("/api/auth/login", "{\"usuario\":\"profe.laura\",\"clave\":\"otraClave1\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.exito").value(false));
        enviar("/api/auth/login", "{\"usuario\":\"no.existe\",\"clave\":\"otraClave1\"}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Cinco fallos seguidos bloquean la cuenta (423)")
    void bloqueo() throws Exception {
        registrarDocente();
        for (int i = 0; i < 5; i++) {
            enviar("/api/auth/login", "{\"usuario\":\"profe.laura\",\"clave\":\"mala12345\"}");
        }
        enviar("/api/auth/login", "{\"usuario\":\"profe.laura\",\"clave\":\"Frances2026\"}")
                .andExpect(status().isLocked());
    }
}
