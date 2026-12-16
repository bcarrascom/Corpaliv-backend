package com.example.corpalivapp.data.remote

import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.CambioContrasena
import com.example.corpalivapp.data.model.CambioRol
import com.example.corpalivapp.data.model.ConfirmacionRecuperacion
import com.example.corpalivapp.data.model.InicioSesion
import com.example.corpalivapp.data.model.Registro
import com.example.corpalivapp.data.model.RespuestaRecuperacion
import com.example.corpalivapp.data.model.SolicitudRecuperacion
import com.example.corpalivapp.data.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints de ms-usuarios (puerto 8084) que usa la app.
// @Header("X-Usuario-Id"): el servidor revisa con ese id quién hace la petición.
interface UsuarioApiService {

    // POST api/usuarios/registro  → la cuenta nueva (rol COLABORADOR)
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: Registro): Usuario

    // POST api/usuarios/login  → el usuario con su rol (401 si la contraseña no calza)
    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body datos: InicioSesion): Usuario

    // PUT api/usuarios/5  → perfil actualizado
    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Body datos: ActualizacionPerfil
    ): Usuario

    // PUT api/usuarios/5/contrasena  (responde 204, sin cuerpo)
    @PUT("api/usuarios/{id}/contrasena")
    suspend fun cambiarContrasena(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Body datos: CambioContrasena
    )

    // POST api/usuarios/recuperacion  → código de 6 números
    @POST("api/usuarios/recuperacion")
    suspend fun solicitarRecuperacion(@Body datos: SolicitudRecuperacion): RespuestaRecuperacion

    // POST api/usuarios/recuperacion/confirmar  (responde 204, sin cuerpo)
    @POST("api/usuarios/recuperacion/confirmar")
    suspend fun confirmarRecuperacion(@Body datos: ConfirmacionRecuperacion)

    // ---------- Solo ADMINISTRADOR ----------

    // GET api/usuarios  → todas las cuentas
    @GET("api/usuarios")
    suspend fun listar(@Header("X-Usuario-Id") idSolicitante: Long): List<Usuario>

    // PATCH api/usuarios/5/rol  con { "rol": "VINCULACION" }
    @PATCH("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Body cambio: CambioRol
    ): Usuario

    // DELETE api/usuarios/5  (responde 204, sin cuerpo)
    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") idSolicitante: Long
    )
}
