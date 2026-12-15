package com.example.corpalivapp.data.remote

import com.example.corpalivapp.data.model.CambioEstado
import com.example.corpalivapp.data.model.Colaboracion
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints de ms-colaboraciones (puerto 8083) que usa la app.
// Todos piden el encabezado X-Usuario-Id: el servidor revisa el rol y si la solicitud es tuya.
interface ColaboracionApiService {

    // GET api/colaboraciones?correo=ana@mail.cl  (si correo es null, trae todas: solo el equipo)
    @GET("api/colaboraciones")
    suspend fun listar(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Query("correo") correo: String?
    ): List<Colaboracion>

    // POST api/colaboraciones  con la solicitud en el cuerpo (JSON)
    @POST("api/colaboraciones")
    suspend fun crear(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Body colaboracion: Colaboracion
    ): Colaboracion

    // PUT api/colaboraciones/5  reemplaza los datos (el servidor no cambia el estado)
    @PUT("api/colaboraciones/{id}")
    suspend fun actualizar(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Path("id") id: Long,
        @Body colaboracion: Colaboracion
    ): Colaboracion

    // PATCH api/colaboraciones/5/estado  con { "estado": "Contactado" }
    @PATCH("api/colaboraciones/{id}/estado")
    suspend fun cambiarEstado(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Path("id") id: Long,
        @Body cambio: CambioEstado
    ): Colaboracion

    // DELETE api/colaboraciones/5  (el servidor responde 204, sin cuerpo)
    @DELETE("api/colaboraciones/{id}")
    suspend fun eliminar(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Path("id") id: Long
    )
}
