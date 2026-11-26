package co.plexplay.api.dto;

/** Formato común de todas las respuestas de la API. */
public record Respuesta(boolean exito, String mensaje, Object datos) {

    public static Respuesta ok(String mensaje, Object datos) {
        return new Respuesta(true, mensaje, datos);
    }

    public static Respuesta error(String mensaje, Object datos) {
        return new Respuesta(false, mensaje, datos);
    }
}
