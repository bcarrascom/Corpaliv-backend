package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.ProgramaFavorito
import com.example.corpalivapp.data.local.ProgramaFavoritoDao
import com.example.corpalivapp.data.model.Programa
import com.example.corpalivapp.data.remote.ProgramaApiService

class ProgramaRepository(
    private val api: ProgramaApiService,
    private val favoritoDao: ProgramaFavoritoDao
) {
    suspend fun obtenerPublicados(): List<Programa> = api.listarPublicados()

    fun observarFavoritos() = favoritoDao.observarIds()

    suspend fun guardarFavorito(programaId: Long, favorito: Boolean) {
        val registro = ProgramaFavorito(programaId)
        if (favorito) {
            favoritoDao.insertar(registro)
        } else {
            favoritoDao.eliminar(registro)
        }
    }
}
