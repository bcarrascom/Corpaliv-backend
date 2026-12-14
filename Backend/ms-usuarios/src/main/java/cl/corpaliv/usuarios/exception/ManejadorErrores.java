package cl.corpaliv.usuarios.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Atrapa las excepciones de todos los controllers y las convierte en JSON con su código HTTP.
@RestControllerAdvice
public class ManejadorErrores {

    // Un solo método para todos los errores de negocio (401, 403, 404, 409, 400).
    // El código lo decide cada subclase con getEstadoHttp(): eso es polimorfismo.
    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<RespuestaError> errorDeNegocio(ExcepcionNegocio excepcion) {
        RespuestaError cuerpo = new RespuestaError(excepcion.getMessage(), Map.of());
        return ResponseEntity.status(excepcion.getEstadoHttp()).body(cuerpo);
    }

    // 400: falló alguna validación de los datos (@NotBlank, @Pattern, etc.).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError datosInvalidos(MethodArgumentNotValidException excepcion) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : excepcion.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        return new RespuestaError("Datos inválidos", errores);
    }

    // 400: el cuerpo no es un JSON válido (por ejemplo, un rol que no existe).
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError jsonInvalido(HttpMessageNotReadableException excepcion) {
        return new RespuestaError("El cuerpo de la petición no es un JSON válido", Map.of());
    }

    // 401: falta el encabezado X-Usuario-Id en una petición que necesita saber quién la hace.
    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public RespuestaError sinSesion(MissingRequestHeaderException excepcion) {
        return new RespuestaError("Debes iniciar sesión para hacer esta acción", Map.of());
    }
}
