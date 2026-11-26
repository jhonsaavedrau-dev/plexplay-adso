package co.plexplay.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpos JSON que recibe y devuelve el servicio. */
public final class Peticiones {

    private Peticiones() {
    }

    /** POST /api/auth/registro */
    public record Registro(
            @NotBlank(message = "El usuario es obligatorio.")
            @Pattern(regexp = "^[a-zA-Z0-9._]{4,30}$",
                     message = "El usuario debe tener de 4 a 30 caracteres: letras, números, punto o guion bajo.")
            String usuario,

            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres.")
            String nombre,

            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contraseña debe tener al menos una letra y un número.")
            String clave) {
    }

    /** POST /api/auth/login */
    public record Login(
            @NotBlank(message = "El usuario es obligatorio.") String usuario,
            @NotBlank(message = "La contraseña es obligatoria.") String clave) {
    }

    /** Respuesta común: indica si la operación salió bien y un mensaje para mostrar. */
    public record Respuesta(boolean exito, String mensaje, Object datos) {
        public static Respuesta ok(String mensaje, Object datos) {
            return new Respuesta(true, mensaje, datos);
        }

        public static Respuesta error(String mensaje, Object datos) {
            return new Respuesta(false, mensaje, datos);
        }
    }
}
