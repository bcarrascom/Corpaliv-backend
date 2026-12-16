package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.CambioEstado
import com.example.corpalivapp.data.model.Colaboracion
import com.example.corpalivapp.data.remote.ColaboracionApiService
import kotlinx.coroutines.flow.first

// Intermediario entre los ViewModels y ms-colaboraciones.
// Agrega a cada petición el id de la sesión (encabezado X-Usuario-Id): así los ViewModels
// no tienen que saber quién inició sesión; el servidor revisa los permisos con ese id.
class ColaboracionRepository(
    private val api: ColaboracionApiService,
    private val sesion: SesionLocal
) {
    companion object {
        // Id que se envía si no hay sesión: no existe en ms-usuarios, así que el servidor
        // responde 401 "Tu sesión no es válida" y la pantalla muestra ese mensaje.
        const val SIN_SESION = 0L
    }

    // Panel de vinculación: todas las solicitudes.
    suspend fun obtenerTodas(): List<Colaboracion> {
        return api.listar(idSesion(), null)
    }

    // "Mis solicitudes": solo las de un correo.
    suspend fun obtenerPorCorreo(correo: String): List<Colaboracion> {
        return api.listar(idSesion(), correo)
    }

    suspend fun crear(colaboracion: Colaboracion): Colaboracion {
        return api.crear(idSesion(), colaboracion)
    }

    suspend fun actualizar(id: Long, colaboracion: Colaboracion): Colaboracion {
        return api.actualizar(idSesion(), id, colaboracion)
    }

    suspend fun cambiarEstado(id: Long, nuevoEstado: String): Colaboracion {
        return api.cambiarEstado(idSesion(), id, CambioEstado(nuevoEstado))
    }

    suspend fun eliminar(id: Long) {
        api.eliminar(idSesion(), id)
    }

    // Lee una vez la sesión guardada en el teléfono (first = el valor actual del Flow).
    private suspend fun idSesion(): Long {
        val usuario = sesion.usuario.first()
        if (usuario == null) {
            return SIN_SESION
        }
        return usuario.id
    }
}
