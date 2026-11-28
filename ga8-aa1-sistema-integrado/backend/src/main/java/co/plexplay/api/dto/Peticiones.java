package co.plexplay.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Cuerpos JSON de entrada con sus validaciones. */
// Clase contenedora de tipos anidados (records, interfaces o excepciones): no necesita métodos estáticos.
@SuppressWarnings("PMD.MissingStaticMethodInNonInstantiatableClass")
public final class Peticiones {

    private Peticiones() {
    }

    public record Registro(
            @NotBlank(message = "El usuario es obligatorio.")
            @Pattern(regexp = "^[a-zA-Z0-9._]{4,30}$", message = "El usuario debe tener de 4 a 30 caracteres: letras, números, punto o guion bajo.")
            String usuario,
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres.")
            String nombre,
            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contraseña debe tener al menos una letra y un número.")
            String clave) {
    }

    public record Login(
            @NotBlank(message = "El usuario es obligatorio.") String usuario,
            @NotBlank(message = "La contraseña es obligatoria.") String clave) {
    }

    /** Estudiante: el grupo llega como id. */
    public record EstudianteDatos(
            @NotBlank(message = "El nombre es obligatorio.") String nombreCompleto,
            @NotBlank(message = "El correo es obligatorio.") String correo,
            @NotNull(message = "La fecha de nacimiento es obligatoria.") LocalDate fechaNacimiento,
            @NotNull(message = "El grupo es obligatorio.") Long idGrupo) {
    }

    /** Intento: el estudiante y la lección llegan como id. */
    public record IntentoDatos(
            @NotNull(message = "El estudiante es obligatorio.") Long idEstudiante,
            @NotNull(message = "La lección es obligatoria.") Long idLeccion,
            @NotNull(message = "La fecha es obligatoria.")
            @PastOrPresent(message = "La fecha no puede estar en el futuro.") LocalDate fecha,
            @NotNull(message = "El puntaje es obligatorio.")
            @Min(value = 0, message = "El puntaje mínimo es 0.") @Max(value = 100, message = "El puntaje máximo es 100.") Integer puntaje,
            @NotNull(message = "El tiempo es obligatorio.")
            @Min(value = 30, message = "Un intento dura al menos 30 segundos.")
            @Max(value = 7200, message = "Un intento dura como máximo 7200 segundos.") Integer segundos) {
    }
}
