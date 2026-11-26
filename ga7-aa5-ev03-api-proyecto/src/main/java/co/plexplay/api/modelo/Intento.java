package co.plexplay.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

/** Intento de un estudiante en una lección: cuándo la hizo, qué puntaje sacó y cuánto tardó. */
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer"})
public class Intento {

    /** Puntaje mínimo para considerar aprobada una lección. */
    public static final int PUNTAJE_APROBADO = 70;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Elige el estudiante.")
    @ManyToOne(optional = false)
    private Estudiante estudiante;

    @NotNull(message = "Elige la lección.")
    @ManyToOne(optional = false)
    private Leccion leccion;

    @NotNull(message = "La fecha es obligatoria.")
    @PastOrPresent(message = "La fecha no puede estar en el futuro.")
    private LocalDate fecha;

    @NotNull(message = "El puntaje es obligatorio.")
    @Min(value = 0, message = "El puntaje mínimo es 0.")
    @Max(value = 100, message = "El puntaje máximo es 100.")
    private Integer puntaje;

    @NotNull(message = "El tiempo es obligatorio.")
    @Min(value = 30, message = "Un intento dura al menos 30 segundos.")
    @Max(value = 7200, message = "Un intento dura como máximo 2 horas (7200 segundos).")
    private Integer segundos;

    public boolean isAprobado() {
        return puntaje != null && puntaje >= PUNTAJE_APROBADO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public Leccion getLeccion() { return leccion; }
    public void setLeccion(Leccion leccion) { this.leccion = leccion; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Integer getPuntaje() { return puntaje; }
    public void setPuntaje(Integer puntaje) { this.puntaje = puntaje; }
    public Integer getSegundos() { return segundos; }
    public void setSegundos(Integer segundos) { this.segundos = segundos; }
}
