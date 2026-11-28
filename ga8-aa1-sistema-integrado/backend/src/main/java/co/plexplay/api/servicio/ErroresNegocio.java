package co.plexplay.api.servicio;

/** Excepciones del negocio; el manejador global las convierte en códigos HTTP. */
// Clase contenedora de tipos anidados (records, interfaces o excepciones): no necesita métodos estáticos.
@SuppressWarnings("PMD.MissingStaticMethodInNonInstantiatableClass")
public final class ErroresNegocio {

    private ErroresNegocio() {
    }

    /** 404: el recurso pedido no existe. */
    public static class NoEncontrado extends RuntimeException {
        public NoEncontrado(String mensaje) {
            super(mensaje);
        }
    }

    /** 409: la operación choca con datos existentes (duplicado o con dependencias). */
    public static class Conflicto extends RuntimeException {
        public Conflicto(String mensaje) {
            super(mensaje);
        }
    }
}
