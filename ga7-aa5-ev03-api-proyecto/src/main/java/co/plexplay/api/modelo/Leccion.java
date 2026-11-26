package co.plexplay.api.modelo;

import jakarta.persistence.Column;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Lección de un curso de PLEX PLAY (por ejemplo, «a1-saluer: Saludar y presentarse»).
 * Las anotaciones de Bean Validation definen las reglas de cada campo.
 */
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer"})
public class Leccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código corto en minúsculas con guiones, como los ids de PLEX PLAY. */
    @NotBlank(message = "El código es obligatorio.")
    @Size(min = 3, max = 30, message = "El código debe tener entre 3 y 30 caracteres.")
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
             message = "El código solo admite minúsculas, números y guiones (ejemplo: a1-saluer).")
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @NotBlank(message = "El título es obligatorio.")
    @Size(min = 5, max = 80, message = "El título debe tener entre 5 y 80 caracteres.")
    @Pattern(regexp = "^[^<>{}$]*$", message = "El título no puede contener los caracteres < > { } $.")
    @Column(nullable = false, length = 80)
    private String titulo;

    @NotNull(message = "Elige el idioma.")
    @Pattern(regexp = "fr|en", message = "El idioma debe ser fr o en.")
    @Column(nullable = false, length = 2)
    private String idioma;

    @NotNull(message = "Elige el nivel.")
    @Pattern(regexp = "A1|A2|B1|B2|C1", message = "El nivel debe ser A1, A2, B1, B2 o C1.")
    @Column(nullable = false, length = 2)
    private String nivel;

    @NotNull(message = "La unidad es obligatoria.")
    @Min(value = 1, message = "La unidad mínima es 1.")
    @Max(value = 20, message = "La unidad máxima es 20.")
    private Integer unidad;

    @NotNull(message = "Los minutos son obligatorios.")
    @Min(value = 3, message = "Una lección dura al menos 3 minutos.")
    @Max(value = 90, message = "Una lección dura como máximo 90 minutos.")
    private Integer minutosEstimados;

    @NotNull(message = "El XP es obligatorio.")
    @Min(value = 5, message = "El XP mínimo es 5.")
    @Max(value = 500, message = "El XP máximo es 500.")
    private Integer xp;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo == null ? null : codigo.trim(); }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo == null ? null : titulo.trim(); }
    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public Integer getUnidad() { return unidad; }
    public void setUnidad(Integer unidad) { this.unidad = unidad; }
    public Integer getMinutosEstimados() { return minutosEstimados; }
    public void setMinutosEstimados(Integer minutosEstimados) { this.minutosEstimados = minutosEstimados; }
    public Integer getXp() { return xp; }
    public void setXp(Integer xp) { this.xp = xp; }
}
