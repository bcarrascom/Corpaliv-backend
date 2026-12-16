package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.validacion.CuentaValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Formulario de inicio de sesión. Valida los campos y le pide al servidor que revise la contraseña.
class LoginViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginEstado())
    val estado: StateFlow<LoginEstado> = _estado.asStateFlow()

    fun cambiarCorreo(valor: String) {
        _estado.value = _estado.value.copy(
            correo = valor,
            errorCorreo = CuentaValidador.validarCorreo(valor),
            errorEnvio = null
        )
    }

    fun cambiarContrasena(valor: String) {
        _estado.value = _estado.value.copy(
            contrasena = valor,
            errorContrasena = CuentaValidador.validarContrasenaIngresada(valor),
            errorEnvio = null
        )
    }

    fun iniciarSesion() {
        val actual = _estado.value
        val errorCorreo = CuentaValidador.validarCorreo(actual.correo)
        val errorContrasena = CuentaValidador.validarContrasenaIngresada(actual.contrasena)
        _estado.value = actual.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena)
        if (errorCorreo != null || errorContrasena != null) {
            return
        }

        _estado.value = _estado.value.copy(enviando = true, errorEnvio = null)
        viewModelScope.launch {
            try {
                repository.iniciarSesion(actual.correo.trim(), actual.contrasena)
                _estado.value = LoginEstado(ingresoExitoso = true)
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    enviando = false,
                    errorEnvio = "No se pudo conectar con el servidor. Revisa tu conexión."
                )
            } catch (e: HttpException) {
                // 401 trae "Correo o contraseña incorrectos" desde ms-usuarios.
                val mensaje = LectorErrores.mensaje(e, "No se pudo iniciar sesión (error ${e.code()}).")
                _estado.value = _estado.value.copy(enviando = false, errorEnvio = mensaje)
            }
        }
    }

    // La pantalla avisa que ya navegó al inicio.
    fun ingresoAtendido() {
        _estado.value = LoginEstado()
    }
}
