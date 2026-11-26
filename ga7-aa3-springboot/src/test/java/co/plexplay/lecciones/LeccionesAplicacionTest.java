package co.plexplay.lecciones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import co.plexplay.lecciones.repositorio.EstudianteRepositorio;
import co.plexplay.lecciones.servicio.ProgresoServicio;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de las historias de usuario HU-05 a HU-08 y de sus validaciones. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LeccionesAplicacionTest {

    @Autowired MockMvc mvc;
    @Autowired ProgresoServicio progreso;
    @Autowired EstudianteRepositorio estudiantes;

    @Test
    @DisplayName("HU-05: registra una lección válida")
    void registraLeccion() throws Exception {
        mvc.perform(post("/lecciones").param("codigo", "a1-couleurs").param("titulo", "Los colores")
                        .param("idioma", "fr").param("nivel", "A1").param("unidad", "2")
                        .param("minutosEstimados", "10").param("xp", "15"))
                .andExpect(redirectedUrl("/lecciones"))
                .andExpect(flash().attributeExists("exito"));
    }

    @Test
    @DisplayName("HU-05: rechaza código con mayúsculas y caracteres especiales")
    void validaCodigo() throws Exception {
        mvc.perform(post("/lecciones").param("codigo", "A1 Saludo!").param("titulo", "Los colores")
                        .param("idioma", "fr").param("nivel", "A1").param("unidad", "2")
                        .param("minutosEstimados", "10").param("xp", "15"))
                .andExpect(view().name("lecciones/formulario"))
                .andExpect(model().attributeHasFieldErrors("leccion", "codigo"));
    }

    @Test
    @DisplayName("HU-05: rechaza código repetido, título corto y números fuera de rango")
    void validaVarios() throws Exception {
        mvc.perform(post("/lecciones").param("codigo", "a1-saluer").param("titulo", "Hola")
                        .param("idioma", "fr").param("nivel", "Z9").param("unidad", "0")
                        .param("minutosEstimados", "200").param("xp", "abc"))
                .andExpect(view().name("lecciones/formulario"))
                .andExpect(model().attributeHasFieldErrors("leccion", "codigo", "titulo", "nivel", "unidad", "minutosEstimados", "xp"));
    }

    @Test
    @DisplayName("HU-06: no deja eliminar una lección con intentos")
    void noEliminaConIntentos() throws Exception {
        mvc.perform(post("/lecciones/1/eliminar"))
                .andExpect(redirectedUrl("/lecciones"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    @DisplayName("HU-07: registra un intento y rechaza fechas futuras y puntajes fuera de rango")
    void intentos() throws Exception {
        mvc.perform(post("/intentos").param("estudiante", "2").param("leccion", "3")
                        .param("fecha", LocalDate.now().toString()).param("puntaje", "88").param("segundos", "600"))
                .andExpect(redirectedUrl("/progreso"));
        mvc.perform(post("/intentos").param("estudiante", "2").param("leccion", "3")
                        .param("fecha", LocalDate.now().plusDays(3).toString()).param("puntaje", "120").param("segundos", "5"))
                .andExpect(view().name("progreso/intento"))
                .andExpect(model().attributeHasFieldErrors("intento", "fecha", "puntaje", "segundos"));
    }

    @Test
    @DisplayName("HU-08: calcula el progreso con el mejor intento por lección")
    void calculaProgreso() throws Exception {
        var resumen = progreso.resumenDe(estudiantes.findById(1L).orElseThrow());
        assertThat(resumen.intentos()).isEqualTo(3);
        assertThat(resumen.aprobadas()).isEqualTo(2);
        assertThat(resumen.xpGanado()).isEqualTo(35);
        assertThat(resumen.promedio()).isEqualTo(80.3);
        mvc.perform(get("/progreso/1")).andExpect(status().isOk());
    }
}
