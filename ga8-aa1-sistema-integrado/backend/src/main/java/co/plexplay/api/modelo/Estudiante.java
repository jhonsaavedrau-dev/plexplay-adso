package co.plexplay.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Locale;

/** Estudiante inscrito en un grupo. */
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer"})
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L} '\\-]*\\s[\\p{L} '\\-]+$",
             message = "Escribe nombre y apellido, solo con letras, espacios, apóstrofos o guiones.")
    @Column(nullable = false, length = 80)
    private String nombreCompleto;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no tiene un formato válido.")
    // @Email acepta "nombre@dominio" sin extensión; se exige la misma regla del formulario (DEF-002, GA9)
    @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$", message = "El correo no tiene un formato válido.")
    @Size(max = 100, message = "El correo admite máximo 100 caracteres.")
    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe estar en el pasado.")
    private LocalDate fechaNacimiento;

    @NotNull(message = "El grupo es obligatorio.")
    @ManyToOne(optional = false)
    private Grupo grupo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto == null ? null : nombreCompleto.trim(); }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo == null ? null : correo.trim().toLowerCase(Locale.ROOT); }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
}
