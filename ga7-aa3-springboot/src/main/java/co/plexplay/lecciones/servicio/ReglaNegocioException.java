package co.plexplay.lecciones.servicio;

/** Se lanza cuando una operación no cumple una regla del negocio. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
