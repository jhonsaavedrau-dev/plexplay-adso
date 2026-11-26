package co.plexplay.docente.modelo;

import java.time.LocalDate;

/**
 * Estudiante inscrito en un grupo del panel docente de PLEX PLAY.
 * Corresponde a una fila de la tabla {@code estudiante}.
 */
public class Estudiante {

    private int idEstudiante;
    private int idGrupo;
    private String nombreCompleto;
    private String correo;
    private LocalDate fechaNacimiento;
    private int xpTotal;
    private int rachaDias;
    private boolean activo = true;

    public Estudiante() {
    }

    public Estudiante(int idGrupo, String nombreCompleto, String correo,
                      LocalDate fechaNacimiento, int xpTotal, int rachaDias) {
        this.idGrupo = idGrupo;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.fechaNacimiento = fechaNacimiento;
        this.xpTotal = xpTotal;
        this.rachaDias = rachaDias;
    }

    public int getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public int getXpTotal() { return xpTotal; }
    public void setXpTotal(int xpTotal) { this.xpTotal = xpTotal; }

    public int getRachaDias() { return rachaDias; }
    public void setRachaDias(int rachaDias) { this.rachaDias = rachaDias; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return String.format("%-4d %-28s %-30s grupo %-2d %6d XP  racha %d",
                idEstudiante, nombreCompleto, correo, idGrupo, xpTotal, rachaDias);
    }
}
