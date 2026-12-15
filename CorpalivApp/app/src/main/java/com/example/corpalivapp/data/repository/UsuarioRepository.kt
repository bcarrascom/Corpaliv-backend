package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.CambioContrasena
import com.example.corpalivapp.data.model.CambioRol
import com.example.corpalivapp.data.model.ConfirmacionRecuperacion
import com.example.corpalivapp.data.model.InicioSesion
import com.example.corpalivapp.data.model.Registro
import com.example.corpalivapp.data.model.RespuestaRecuperacion
import com.example.corpalivapp.data.model.SolicitudRecuperacion
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.UsuarioApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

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

    // ---------- Administración (el servidor exige rol ADMINISTRADOR) ----------

    suspend fun listarUsuarios(): List<Usuario> {
        return api.listar(idSesion())
    }

    suspend fun cambiarRol(idUsuario: Long, rolNuevo: String): Usuario {
        return api.cambiarRol(idUsuario, idSesion(), CambioRol(rolNuevo))
    }

    suspend fun eliminarUsuario(idUsuario: Long) {
        api.eliminar(idUsuario, idSesion())
    }

    // Id de quien tiene la sesión. Sin sesión se envía 0 y el servidor responde 404/401.
    private suspend fun idSesion(): Long {
        val usuario = sesion.usuario.first()
        if (usuario == null) {
            return ColaboracionRepository.SIN_SESION
        }
        return usuario.id
    }
}
