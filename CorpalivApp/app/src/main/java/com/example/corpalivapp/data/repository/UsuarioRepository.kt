package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.CambioContrasena
import com.example.corpalivapp.data.model.ConfirmacionRecuperacion
import com.example.corpalivapp.data.model.InicioSesion
import com.example.corpalivapp.data.model.Registro
import com.example.corpalivapp.data.model.RespuestaRecuperacion
import com.example.corpalivapp.data.model.SolicitudRecuperacion
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.UsuarioApiService
import kotlinx.coroutines.flow.Flow

// Intermediario entre los ViewModels de la cuenta y sus dos fuentes de datos:
// - ms-usuarios (remoto): crea cuentas, valida contraseñas, guarda perfiles.
// - SesionLocal (DataStore, en el teléfono): recuerda quién inició sesión.
// Los ViewModels no saben de dónde viene cada dato: eso lo decide el repositorio.
class UsuarioRepository(
    private val api: UsuarioApiService,
    private val sesion: SesionLocal
) {
    // Sesión guardada en el teléfono (null = Visitante).
    val sesionActual: Flow<Usuario?> = sesion.usuario

    // Crea la cuenta en el servidor y deja la sesión iniciada.
    suspend fun registrar(datos: Registro): Usuario {
        val usuario = api.registrar(datos)
        sesion.guardar(usuario)
        return usuario
    }

    // Valida la contraseña en el servidor y, si es correcta, guarda la sesión en el teléfono.
    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario {
        val usuario = api.iniciarSesion(InicioSesion(correo, contrasena))
        sesion.guardar(usuario)
        return usuario
    }

    // Guarda el perfil en el servidor y actualiza la copia local (nombre y organización nuevos).
    suspend fun actualizarPerfil(usuario: Usuario, datos: ActualizacionPerfil): Usuario {
        val actualizado = api.actualizarPerfil(usuario.id, usuario.id, datos)
        sesion.guardar(actualizado)
        return actualizado
    }

    suspend fun cambiarContrasena(usuario: Usuario, actual: String, nueva: String) {
        api.cambiarContrasena(usuario.id, usuario.id, CambioContrasena(actual, nueva))
    }

    suspend fun solicitarRecuperacion(correo: String): RespuestaRecuperacion {
        return api.solicitarRecuperacion(SolicitudRecuperacion(correo))
    }

    suspend fun confirmarRecuperacion(correo: String, codigo: String, nueva: String) {
        api.confirmarRecuperacion(ConfirmacionRecuperacion(correo, codigo, nueva))
    }

    suspend fun cerrarSesion() {
        sesion.cerrar()
    }
}
