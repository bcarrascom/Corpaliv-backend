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

// Recuperación de contraseña con un código de 6 números que genera ms-usuarios.
class RecuperacionViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperacionEstado())
    val estado: StateFlow<RecuperacionEstado> = _estado.asStateFlow()

    // ---------- Paso 1: pedir el código ----------

    fun cambiarCorreo(valor: String) {
        _estado.value = _estado.value.copy(
            correo = valor,
            errorCorreo = CuentaValidador.validarCorreo(valor),
            errorEnvio = null
        )
    }

    fun solicitarCodigo() {
        val correo = _estado.value.correo.trim()
        val error = CuentaValidador.validarCorreo(correo)
        if (error != null) {
            _estado.value = _estado.value.copy(errorCorreo = error)
            return
        }

        _estado.value = _estado.value.copy(enviando = true, errorEnvio = null)
        viewModelScope.launch {
            try {
                val respuesta = repository.solicitarRecuperacion(correo)
                _estado.value = _estado.value.copy(
                    enviando = false,
                    codigoRecibido = respuesta.codigo,
                    minutosVigencia = respuesta.minutosVigencia
                )
            } catch (e: IOException) {
                errorDeConexion()
            } catch (e: HttpException) {
                // 400 trae "No hay una cuenta con ese correo".
                errorDelServidor(e, "No se pudo enviar el código (error ${e.code()}).")
            }
        }
    }

    // ---------- Paso 2: código y contraseña nueva ----------

    fun cambiarCodigo(valor: String) {
        _estado.value = _estado.value.copy(
            codigo = valor,
            errorCodigo = CuentaValidador.validarCodigo(valor),
            errorEnvio = null
        )
    }

    fun cambiarContrasena(valor: String) {
        var errorRepetir = _estado.value.errorRepetir
        if (_estado.value.repetirContrasena.isNotEmpty()) {
            errorRepetir = CuentaValidador.validarConfirmacion(valor, _estado.value.repetirContrasena)
        }
        _estado.value = _estado.value.copy(
            contrasena = valor,
            errorContrasena = CuentaValidador.validarContrasenaNueva(valor),
            errorRepetir = errorRepetir
        )
    }

    fun cambiarRepetirContrasena(valor: String) {
        _estado.value = _estado.value.copy(
            repetirContrasena = valor,
            errorRepetir = CuentaValidador.validarConfirmacion(_estado.value.contrasena, valor)
        )
    }

    fun confirmar() {
        val actual = _estado.value
        val validado = actual.copy(
            errorCodigo = CuentaValidador.validarCodigo(actual.codigo),
            errorContrasena = CuentaValidador.validarContrasenaNueva(actual.contrasena),
            errorRepetir = CuentaValidador.validarConfirmacion(actual.contrasena, actual.repetirContrasena)
        )
        _estado.value = validado
        if (validado.errorCodigo != null || validado.errorContrasena != null || validado.errorRepetir != null) {
            return
        }

        _estado.value = _estado.value.copy(enviando = true, errorEnvio = null)
        viewModelScope.launch {
            try {
                repository.confirmarRecuperacion(
                    validado.correo.trim(),
                    validado.codigo.trim(),
                    validado.contrasena
                )
                _estado.value = RecuperacionEstado(recuperada = true)
            } catch (e: IOException) {
                errorDeConexion()
            } catch (e: HttpException) {
                // 400 trae "El código es incorrecto o ya venció".
                errorDelServidor(e, "No se pudo cambiar la contraseña (error ${e.code()}).")
            }
        }
    }

    // Vuelve al paso 1 (por ejemplo, para pedir otro código).
    fun volverAPedirCodigo() {
        _estado.value = RecuperacionEstado(correo = _estado.value.correo)
    }

    // La pantalla avisa que ya volvió al login.
    fun recuperacionAtendida() {
        _estado.value = RecuperacionEstado()
    }

    private fun errorDeConexion() {
        _estado.value = _estado.value.copy(
            enviando = false,
            errorEnvio = "No se pudo conectar con el servidor. Revisa tu conexión."
        )
    }

    private fun errorDelServidor(e: HttpException, porDefecto: String) {
        val mensaje = LectorErrores.mensaje(e, porDefecto)
        _estado.value = _estado.value.copy(enviando = false, errorEnvio = mensaje)
    }
}
