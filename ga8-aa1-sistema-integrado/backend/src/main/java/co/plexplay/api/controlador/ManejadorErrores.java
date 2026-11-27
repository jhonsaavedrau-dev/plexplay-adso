package co.plexplay.api.controlador;

import co.plexplay.api.dto.Respuesta;
import co.plexplay.api.servicio.ErroresNegocio.Conflicto;
import co.plexplay.api.servicio.ErroresNegocio.NoEncontrado;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduce las excepciones a respuestas JSON con el código HTTP adecuado. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Respuesta> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Respuesta.error("Hay datos inválidos en la petición.", campos));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Respuesta> restricciones(ConstraintViolationException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(v -> campos.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
        return ResponseEntity.badRequest().body(Respuesta.error("Hay datos inválidos en la petición.", campos));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Respuesta> formato(Exception ex) {
        return ResponseEntity.badRequest().body(Respuesta.error(
                "La petición tiene un formato inválido (JSON mal escrito, fecha que no es AAAA-MM-DD o texto donde va un número).", null));
    }

    @ExceptionHandler(NoEncontrado.class)
    public ResponseEntity<Respuesta> noEncontrado(NoEncontrado ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Respuesta.error(ex.getMessage(), null));
    }

    @ExceptionHandler(Conflicto.class)
    public ResponseEntity<Respuesta> conflicto(Conflicto ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Respuesta.error(ex.getMessage(), null));
    }
}
