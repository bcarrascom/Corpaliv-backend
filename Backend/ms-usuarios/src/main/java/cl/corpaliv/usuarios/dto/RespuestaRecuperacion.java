package cl.corpaliv.usuarios.dto;

// Respuesta de POST /api/usuarios/recuperacion.
// En una app publicada el código se enviaría por correo y NO viajaría en la respuesta.
// Como este proyecto no tiene servidor de correo, se devuelve para que la app lo muestre
// en una notificación (simula el correo).
public record RespuestaRecuperacion(String mensaje, String codigo, int minutosVigencia) {
}
