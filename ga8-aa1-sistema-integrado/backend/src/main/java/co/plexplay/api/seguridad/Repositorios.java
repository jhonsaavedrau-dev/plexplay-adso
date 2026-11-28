package co.plexplay.api.seguridad;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Repositorios de usuarios y sesiones. */
// Clase contenedora de tipos anidados (records, interfaces o excepciones): no necesita métodos estáticos.
@SuppressWarnings("PMD.MissingStaticMethodInNonInstantiatableClass")
public final class Repositorios {

    private Repositorios() {
    }

    public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {
        Optional<Usuario> findByUsuario(String usuario);

        boolean existsByUsuario(String usuario);
    }

    public interface SesionRepositorio extends JpaRepository<Sesion, String> {
        @Modifying
        @Query("delete from Sesion s where s.expira < :ahora")
        int borrarVencidas(Instant ahora);
    }
}
