package co.plexplay.api.seguridad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/**
 * Sesión abierta con un token. En la base solo se guarda el SHA-256 del token:
 * si alguien leyera la tabla no podría usar los tokens.
 */
@Entity
public class Sesion {

    @Id
    @Column(length = 64)
    private String hashToken;

    @ManyToOne(optional = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant expira;

    protected Sesion() {
        // Constructor vacío que exige JPA para crear la entidad al leerla de la base.
    }

    public Sesion(String hashToken, Usuario usuario, Instant expira) {
        this.hashToken = hashToken;
        this.usuario = usuario;
        this.expira = expira;
    }

    public String getHashToken() { return hashToken; }
    public Usuario getUsuario() { return usuario; }
    public Instant getExpira() { return expira; }
}
