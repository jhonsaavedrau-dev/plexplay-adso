package co.plexplay.docente.servicio;

/** Se lanza cuando un dato no cumple una regla del negocio. */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
