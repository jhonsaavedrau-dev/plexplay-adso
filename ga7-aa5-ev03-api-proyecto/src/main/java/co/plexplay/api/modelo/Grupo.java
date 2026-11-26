package co.plexplay.api.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Grupo de estudiantes que sigue un docente. */
@Entity
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del grupo es obligatorio.")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.")
    @Pattern(regexp = "^[^<>{}$]*$", message = "El nombre no puede contener < > { } $.")
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @NotBlank(message = "El idioma es obligatorio.")
    @Pattern(regexp = "fr|en", message = "El idioma debe ser fr o en.")
    @Column(nullable = false, length = 2)
    private String idioma;

    @NotBlank(message = "El nivel es obligatorio.")
    @Pattern(regexp = "A1|A2|B1|B2|C1", message = "El nivel debe ser A1, A2, B1, B2 o C1.")
    @Column(nullable = false, length = 2)
    private String nivel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? null : nombre.trim(); }
    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
}
