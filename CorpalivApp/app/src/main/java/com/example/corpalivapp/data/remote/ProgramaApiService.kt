package com.example.corpalivapp.data.remote

import com.example.corpalivapp.data.model.Programa
import retrofit2.http.GET

interface ProgramaApiService {
    @GET("api/programas/publicados")
    suspend fun listarPublicados(): List<Programa>
}
