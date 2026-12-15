package com.example.corpalivapp.data.remote

import com.example.corpalivapp.data.model.Producto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints de ms-productos que usa la app. Retrofit genera la implementación.
// Ver el catálogo es libre; crear, editar y eliminar piden X-Usuario-Id de un Administrador.
interface ProductoApiService {

    // GET http://10.0.2.2:8081/api/productos
    @GET("api/productos")
    suspend fun listar(): List<Producto>

    // POST api/productos  (el id que viaja se ignora: lo asigna la base de datos)
    @POST("api/productos")
    suspend fun crear(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Body producto: Producto
    ): Producto

    // PUT api/productos/5
    @PUT("api/productos/{id}")
    suspend fun actualizar(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Path("id") id: Long,
        @Body producto: Producto
    ): Producto

    // DELETE api/productos/5  (responde 204, sin cuerpo)
    @DELETE("api/productos/{id}")
    suspend fun eliminar(
        @Header("X-Usuario-Id") idSolicitante: Long,
        @Path("id") id: Long
    )
}
