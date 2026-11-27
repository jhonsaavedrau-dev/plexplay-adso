package co.plexplay.api.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import co.plexplay.api.dto.Respuesta;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Exige un token válido en «Authorization: Bearer &lt;token&gt;» para todos los
 * servicios /api/**, menos el registro y el inicio de sesión.
 */
@Configuration
public class FiltroToken implements WebMvcConfigurer, HandlerInterceptor {

    public static final String ATRIBUTO_USUARIO = "usuarioAutenticado";

    private final AutenticacionServicio autenticacion;
    private final ObjectMapper json;

    public FiltroToken(AutenticacionServicio autenticacion, ObjectMapper json) {
        this.autenticacion = autenticacion;
        this.json = json;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this).addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/registro", "/api/auth/login");
    }

    /** Permite que la app React (AA4-EV03) consuma la API desde el navegador en desarrollo. */
    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**").allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE").allowedHeaders("*");
    }

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object manejador) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(peticion.getMethod())) {
            return true;
        }
        String encabezado = peticion.getHeader("Authorization");
        String token = encabezado != null && encabezado.startsWith("Bearer ") ? encabezado.substring(7).trim() : null;
        Optional<Usuario> usuario = autenticacion.validarToken(token);
        if (usuario.isEmpty()) {
            respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
            respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
            json.writeValue(respuesta.getWriter(), Respuesta.error(
                    "Falta el token o ya venció. Inicia sesión en /api/auth/login y envía «Authorization: Bearer <token>».", null));
            return false;
        }
        peticion.setAttribute(ATRIBUTO_USUARIO, usuario.get());
        return true;
    }
}
