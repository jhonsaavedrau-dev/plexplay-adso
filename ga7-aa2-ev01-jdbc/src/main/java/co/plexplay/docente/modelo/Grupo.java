package co.plexplay.docente.modelo;

/** Grupo (clase) que un docente crea en PLEX PLAY para seguir a sus estudiantes. */
public class Grupo {

    private int idGrupo;
    private String nombre;
    private String idioma;
    private String nivel;

    public Grupo() {
    }

    public Grupo(int idGrupo, String nombre, String idioma, String nivel) {
        this.idGrupo = idGrupo;
        this.nombre = nombre;
        this.idioma = idioma;
        this.nivel = nivel;
    }

    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    @Override
    public String toString() {
        return String.format("%-3d %-24s %s %s", idGrupo, nombre, idioma.toUpperCase(), nivel);
    }
}
