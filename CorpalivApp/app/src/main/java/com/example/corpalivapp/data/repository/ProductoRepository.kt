package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.data.remote.ProductoApiService
import kotlinx.coroutines.flow.first

// Intermediario entre los ViewModels y ms-productos.
// Para crear, editar y eliminar agrega el id de la sesión: el servidor revisa que sea Administrador.
class ProductoRepository(
    private val api: ProductoApiService,
    private val sesion: SesionLocal
) {
    suspend fun obtenerTodos(): List<Producto> {
        return api.listar()
    }

    suspend fun crear(producto: Producto): Producto {
        return api.crear(idSesion(), producto)
    }

    suspend fun actualizar(id: Long, producto: Producto): Producto {
        return api.actualizar(idSesion(), id, producto)
    }

    suspend fun eliminar(id: Long) {
        api.eliminar(idSesion(), id)
    }

    // Igual que en ColaboracionRepository: sin sesión se envía 0 y el servidor responde 401.
    private suspend fun idSesion(): Long {
        val usuario = sesion.usuario.first()
        if (usuario == null) {
            return ColaboracionRepository.SIN_SESION
        }
        return usuario.id
    }
}
