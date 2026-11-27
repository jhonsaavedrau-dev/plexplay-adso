package co.plexplay.docente.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Validaciones del formulario de registro (las mismas reglas que aplica la API). */
public final class Validaciones {

    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L}][\\p{L} '\\-]*\\s[\\p{L} '\\-]+$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    private Validaciones() {
    }

    /** Devuelve el error o null si el nombre es válido. */
    public static String nombre(String valor) {
        String v = valor == null ? "" : valor.trim();
        if (v.length() < 3 || v.length() > 80) return "El nombre debe tener entre 3 y 80 caracteres.";
        if (!NOMBRE.matcher(v).matches()) return "Escribe nombre y apellido, solo con letras.";
        return null;
    }

    public static String correo(String valor) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) return "El correo es obligatorio.";
        if (v.length() > 100 || !CORREO.matcher(v).matches()) return "El correo no tiene un formato válido.";
        return null;
    }

    /** La fecha va en formato AAAA-MM-DD, en el pasado, y con edad entre 14 y 100 años. */
    public static String fechaNacimiento(String valor, LocalDate hoy) {
        try {
            LocalDate fecha = LocalDate.parse(valor == null ? "" : valor.trim());
            if (!fecha.isBefore(hoy)) return "La fecha debe estar en el pasado.";
            int edad = Period.between(fecha, hoy).getYears();
            if (edad < 14 || edad > 100) return "La edad debe estar entre 14 y 100 años.";
            return null;
        } catch (DateTimeParseException e) {
            return "Usa el formato AAAA-MM-DD.";
        }
    }
}
