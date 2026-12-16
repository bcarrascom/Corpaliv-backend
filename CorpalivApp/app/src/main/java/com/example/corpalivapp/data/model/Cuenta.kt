package com.example.corpalivapp.data.model

// Cuerpos JSON que la app envía a ms-usuarios y respuestas que recibe.
// Los nombres de los campos son iguales a los del servidor, así Gson los arma solo.

// POST api/usuarios/registro
data class Registro(
    val nombre: String,
    val correo: String,
    val organizacion: String,
    val contrasena: String
)

// POST api/usuarios/login
data class InicioSesion(
    val correo: String,
    val contrasena: String
)

// PUT api/usuarios/{id}
data class ActualizacionPerfil(
    val nombre: String,
    val organizacion: String
)

// PUT api/usuarios/{id}/contrasena
data class CambioContrasena(
    val contrasenaActual: String,
    val contrasenaNueva: String
)

// POST api/usuarios/recuperacion
data class SolicitudRecuperacion(
    val correo: String
)

// POST api/usuarios/recuperacion/confirmar
data class ConfirmacionRecuperacion(
    val correo: String,
    val codigo: String,
    val contrasenaNueva: String
)

// Respuesta de la recuperación: el código viaja aquí porque no hay servidor de correo.
data class RespuestaRecuperacion(
    val mensaje: String,
    val codigo: String,
    val minutosVigencia: Int
)

// PATCH api/usuarios/{id}/rol  (solo Administrador): { "rol": "VINCULACION" }
data class CambioRol(
    val rol: String
)

// Cuerpo de las respuestas de error de los microservicios:
// { "mensaje": "...", "errores": { "campo": "mensaje" } }
data class RespuestaError(
    val mensaje: String?,
    val errores: Map<String, String>?
)
