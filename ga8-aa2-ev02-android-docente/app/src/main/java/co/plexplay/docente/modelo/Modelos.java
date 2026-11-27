package co.plexplay.docente.modelo;

/** Objetos del dominio que devuelve la API del panel docente. */
public final class Modelos {

    private Modelos() {
    }

    /** Grupo de estudiantes. */
    public static final class Grupo {
        public final long id;
        public final String nombre;

        public Grupo(long id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre; // lo muestra el Spinner del filtro
        }
    }

    /** Estudiante inscrito en un grupo. */
    public static final class Estudiante {
        public final long id;
        public final String nombreCompleto;
        public final String correo;
        public final String fechaNacimiento;
        public final String grupo;

        public Estudiante(long id, String nombreCompleto, String correo, String fechaNacimiento, String grupo) {
            this.id = id;
            this.nombreCompleto = nombreCompleto;
            this.correo = correo;
            this.fechaNacimiento = fechaNacimiento;
            this.grupo = grupo;
        }
    }

    /** Resumen del progreso de un estudiante. */
    public static final class Progreso {
        public final String nombre;
        public final String grupo;
        public final int intentos;
        public final int leccionesAprobadas;
        public final int xpGanado;
        public final double promedio;

        public Progreso(String nombre, String grupo, int intentos, int leccionesAprobadas, int xpGanado, double promedio) {
            this.nombre = nombre;
            this.grupo = grupo;
            this.intentos = intentos;
            this.leccionesAprobadas = leccionesAprobadas;
            this.xpGanado = xpGanado;
            this.promedio = promedio;
        }
    }

    /** Intento de un estudiante en una lección. */
    public static final class Intento {
        public final String fecha;
        public final String leccion;
        public final int puntaje;
        public final boolean aprobado;

        public Intento(String fecha, String leccion, int puntaje, boolean aprobado) {
            this.fecha = fecha;
            this.leccion = leccion;
            this.puntaje = puntaje;
            this.aprobado = aprobado;
        }
    }
}
