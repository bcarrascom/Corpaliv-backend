package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.validacion.CuentaValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// "Mi perfil": modificar nombre y organización, cambiar la contraseña y cerrar sesión.
class PerfilViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilEstado())
    val estado: StateFlow<PerfilEstado> = _estado.asStateFlow()

    // La pantalla entrega la cuenta de la sesión al abrirse; los campos parten con sus datos.
    fun iniciar(usuario: Usuario) {
        _estado.value = PerfilEstado(
            usuario = usuario,
            nombre = usuario.nombre,
            organizacion = usuario.organizacion
        )
    }

    // ---------- Datos del perfil ----------

    fun cambiarNombre(valor: String) {
        _estado.value = _estado.value.copy(
            nombre = valor,
            errorNombre = CuentaValidador.validarNombre(valor)
        )
    }

    fun cambiarOrganizacion(valor: String) {
        _estado.value = _estado.value.copy(
            organizacion = valor,
            errorOrganizacion = CuentaValidador.validarOrganizacion(valor)
        )
    }

    fun guardarPerfil() {
        val actual = _estado.value
        val usuario = actual.usuario
        if (usuario == null) {
            return
        }
        val errorNombre = CuentaValidador.validarNombre(actual.nombre)
        val errorOrganizacion = CuentaValidador.validarOrganizacion(actual.organizacion)
        _estado.value = actual.copy(errorNombre = errorNombre, errorOrganizacion = errorOrganizacion)
        if (errorNombre != null || errorOrganizacion != null) {
            return
        }

        val datos = ActualizacionPerfil(actual.nombre.trim(), actual.organizacion.trim())
        _estado.value = _estado.value.copy(guardando = true)
        viewModelScope.launch {
            try {
                val actualizado = repository.actualizarPerfil(usuario, datos)
                _estado.value = _estado.value.copy(
                    usuario = actualizado,
                    guardando = false,
                    mensaje = "Perfil actualizado."
                )
            } catch (e: IOException) {
                errorDeConexion()
            } catch (e: HttpException) {
                errorDelServidor(e, "No se pudo guardar el perfil (error ${e.code()}).")
            }
        }
    }

    // ---------- Contraseña ----------

    fun cambiarContrasenaActual(valor: String) {
        _estado.value = _estado.value.copy(
            contrasenaActual = valor,
            errorActual = CuentaValidador.validarContrasenaIngresada(valor)
        )
    }

    fun cambiarContrasenaNueva(valor: String) {
        var errorRepetir = _estado.value.errorRepetir
        if (_estado.value.repetirContrasena.isNotEmpty()) {
            errorRepetir = CuentaValidador.validarConfirmacion(valor, _estado.value.repetirContrasena)
        }
        _estado.value = _estado.value.copy(
            contrasenaNueva = valor,
            errorNueva = CuentaValidador.validarContrasenaNueva(valor),
            errorRepetir = errorRepetir
        )
    }

    fun cambiarRepetirContrasena(valor: String) {
        _estado.value = _estado.value.copy(
            repetirContrasena = valor,
            errorRepetir = CuentaValidador.validarConfirmacion(_estado.value.contrasenaNueva, valor)
        )
    }

    fun guardarContrasena() {
        val actual = _estado.value
        val usuario = actual.usuario
        if (usuario == null) {
            return
        }
        val validado = actual.copy(
            errorActual = CuentaValidador.validarContrasenaIngresada(actual.contrasenaActual),
            errorNueva = CuentaValidador.validarContrasenaNueva(actual.contrasenaNueva),
            errorRepetir = CuentaValidador.validarConfirmacion(actual.contrasenaNueva, actual.repetirContrasena)
        )
        _estado.value = validado
        if (validado.errorActual != null || validado.errorNueva != null || validado.errorRepetir != null) {
            return
        }

        _estado.value = _estado.value.copy(guardando = true)
        viewModelScope.launch {
            try {
                repository.cambiarContrasena(usuario, validado.contrasenaActual, validado.contrasenaNueva)
                // Se vacían los tres campos de contraseña.
                _estado.value = _estado.value.copy(
                    contrasenaActual = "",
                    contrasenaNueva = "",
                    repetirContrasena = "",
                    guardando = false,
                    mensaje = "Contraseña actualizada."
                )
            } catch (e: IOException) {
                errorDeConexion()
            } catch (e: HttpException) {
                // 400 trae "La contraseña actual no es correcta".
                errorDelServidor(e, "No se pudo cambiar la contraseña (error ${e.code()}).")
            }
        }
    }

    // ---------- Sesión ----------

    fun cerrarSesion() {
        viewModelScope.launch {
            repository.cerrarSesion()
            _estado.value = PerfilEstado(sesionCerrada = true)
        }
    }

    // La pantalla avisa que ya mostró el Snackbar.
    fun mensajeMostrado() {
        _estado.value = _estado.value.copy(mensaje = null)
    }

    private fun errorDeConexion() {
        _estado.value = _estado.value.copy(
            guardando = false,
            mensaje = "No se pudo conectar con el servidor. Revisa tu conexión."
        )
    }

    private fun errorDelServidor(e: HttpException, porDefecto: String) {
        val mensaje = LectorErrores.mensaje(e, porDefecto)
        _estado.value = _estado.value.copy(guardando = false, mensaje = mensaje)
    }
}
