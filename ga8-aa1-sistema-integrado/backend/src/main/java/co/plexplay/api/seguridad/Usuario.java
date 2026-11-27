package co.plexplay.api.seguridad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/**
 * Usuario registrado. La contraseña nunca se guarda: solo su hash BCrypt.
 */
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre de usuario único, siempre en minúsculas. */
    @Column(nullable = false, unique = true, length = 30)
    private String usuario;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String hashClave;

    @Column(nullable = false)
    private Instant creadoEn = Instant.now();

    /** Intentos fallidos seguidos; al llegar al límite la cuenta se bloquea un rato. */
    private int intentosFallidos;

    private Instant bloqueadoHasta;

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getHashClave() { return hashClave; }
    public void setHashClave(String hashClave) { this.hashClave = hashClave; }
    public Instant getCreadoEn() { return creadoEn; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public void setIntentosFallidos(int intentosFallidos) { this.intentosFallidos = intentosFallidos; }
    public Instant getBloqueadoHasta() { return bloqueadoHasta; }
    public void setBloqueadoHasta(Instant bloqueadoHasta) { this.bloqueadoHasta = bloqueadoHasta; }
}
