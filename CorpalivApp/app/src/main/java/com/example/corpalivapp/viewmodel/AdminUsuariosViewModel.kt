package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.roles.Rol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Usuarios y roles (solo Administrador): ver las cuentas, cambiar su rol y eliminarlas.
// El servidor (ms-usuarios) vuelve a revisar que quien pide sea Administrador.
class AdminUsuariosViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AdminUsuariosEstado(cargando = true))
    val estado: StateFlow<AdminUsuariosEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = _estado.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val usuarios = repository.listarUsuarios()
                _estado.value = _estado.value.copy(cargando = false, usuarios = usuarios)
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = "No se pudo conectar con el servidor. Revisa tu conexión."
                )
            } catch (e: HttpException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = LectorErrores.mensaje(e, "El servidor respondió con un error (${e.code()}).")
                )
            }
        }
    }

    // rolNuevo: "COLABORADOR", "VINCULACION" o "ADMINISTRADOR" (como los guarda ms-usuarios).
    fun cambiarRol(usuario: Usuario, rolNuevo: String) {
        if (usuario.rol == rolNuevo) {
            return
        }
        viewModelScope.launch {
            try {
                val actualizado = repository.cambiarRol(usuario.id, rolNuevo)
                val nombreRol = Rol.deUsuario(actualizado).nombreVisible
                _estado.value = _estado.value.copy(
                    usuarios = conUsuarioActualizado(actualizado),
                    mensaje = "${actualizado.nombre} ahora es $nombreRol."
                )
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    mensaje = "No se pudo cambiar el rol: sin conexión con el servidor."
                )
            } catch (e: HttpException) {
                // 400 trae, por ejemplo, "No puedes cambiar tu propio rol".
                _estado.value = _estado.value.copy(
                    mensaje = LectorErrores.mensaje(e, "No se pudo cambiar el rol (error ${e.code()}).")
                )
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            try {
                repository.eliminarUsuario(usuario.id)
                _estado.value = _estado.value.copy(
                    usuarios = sinUsuario(usuario.id),
                    mensaje = "Cuenta de ${usuario.nombre} eliminada."
                )
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    mensaje = "No se pudo eliminar: sin conexión con el servidor."
                )
            } catch (e: HttpException) {
                // 400 trae "No puedes eliminar tu propia cuenta".
                _estado.value = _estado.value.copy(
                    mensaje = LectorErrores.mensaje(e, "No se pudo eliminar (error ${e.code()}).")
                )
            }
        }
    }

    fun mensajeMostrado() {
        _estado.value = _estado.value.copy(mensaje = null)
    }

    // Lista nueva con la cuenta actualizada en su lugar.
    private fun conUsuarioActualizado(actualizado: Usuario): List<Usuario> {
        val nuevaLista = mutableListOf<Usuario>()
        for (usuario in _estado.value.usuarios) {
            if (usuario.id == actualizado.id) {
                nuevaLista.add(actualizado)
            } else {
                nuevaLista.add(usuario)
            }
        }
        return nuevaLista
    }

    // Lista nueva sin la cuenta eliminada.
    private fun sinUsuario(id: Long): List<Usuario> {
        val nuevaLista = mutableListOf<Usuario>()
        for (usuario in _estado.value.usuarios) {
            if (usuario.id != id) {
                nuevaLista.add(usuario)
            }
        }
        return nuevaLista
    }
}
