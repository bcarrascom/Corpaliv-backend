package cl.corpaliv.usuarios.exception;

import java.util.Map;

// Cuerpo JSON de toda respuesta de error (mismo formato que los otros microservicios). Ejemplo:
// { "mensaje": "Datos inválidos", "errores": { "correo": "Ingresa un correo válido" } }
// "errores" va vacío cuando el problema no es de un campo en particular.
public record RespuestaError(String mensaje, Map<String, String> errores) {
}
