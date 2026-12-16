package cl.corpaliv.colaboraciones.seguridad;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Convierte los errores de permisos en JSON { "mensaje": ..., "errores": {} },
// el mismo formato que leen la app y los otros errores del proyecto.
@RestControllerAdvice
public class ManejadorPermisos {

    // 401, 403 o 503: el código lo decide cada subclase (polimorfismo).
    @ExceptionHandler(ExcepcionPermiso.class)
    public ResponseEntity<Map<String, Object>> errorDePermiso(ExcepcionPermiso excepcion) {
        return ResponseEntity.status(excepcion.getEstadoHttp()).body(cuerpo(excepcion.getMessage()));
    }

    // 401: falta el encabezado X-Usuario-Id (petición sin sesión iniciada).
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, Object>> sinSesion(MissingRequestHeaderException excepcion) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(cuerpo("Debes iniciar sesión para hacer esta acción"));
    }

    private Map<String, Object> cuerpo(String mensaje) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", mensaje);
        respuesta.put("errores", Map.of());
        return respuesta;
    }
}
