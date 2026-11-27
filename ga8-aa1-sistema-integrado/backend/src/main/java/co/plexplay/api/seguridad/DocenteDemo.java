package co.plexplay.api.seguridad;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Crea el docente de demostración al arrancar, para poder entrar desde la app
 * React sin registrarse primero. Se desactiva con plexplay.docente-demo=false
 * (por ejemplo, en producción).
 */
@Component
@ConditionalOnProperty(name = "plexplay.docente-demo", havingValue = "true", matchIfMissing = true)
public class DocenteDemo implements CommandLineRunner {

    private final AutenticacionServicio autenticacion;

    public DocenteDemo(AutenticacionServicio autenticacion) {
        this.autenticacion = autenticacion;
    }

    @Override
    public void run(String... args) {
        autenticacion.registrar("docente.demo", "Docente de demostración", "Docente2026");
    }
}
