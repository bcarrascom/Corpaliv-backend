package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Registro
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.validacion.CuentaValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Formulario de registro. Toda cuenta nueva queda con el rol COLABORADOR (lo decide el servidor).
class RegistroViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroEstado())
    val estado: StateFlow<RegistroEstado> = _estado.asStateFlow()

    fun cambiarNombre(valor: String) {
        _estado.value = _estado.value.copy(
            nombre = valor,
            errorNombre = CuentaValidador.validarNombre(valor)
        )
    }

    fun cambiarCorreo(valor: String) {
        _estado.value = _estado.value.copy(
            correo = valor,
            errorCorreo = CuentaValidador.validarCorreo(valor)
        )
    }

    fun cambiarOrganizacion(valor: String) {
        _estado.value = _estado.value.copy(
            organizacion = valor,
            errorOrganizacion = CuentaValidador.validarOrganizacion(valor)
        )
    }

    // Al cambiar la contraseña se revisa de nuevo la repetición, si ya se había escrito.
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

    fun registrar() {
        val actual = _estado.value
        val validado = actual.copy(
            errorNombre = CuentaValidador.validarNombre(actual.nombre),
            errorCorreo = CuentaValidador.validarCorreo(actual.correo),
            errorOrganizacion = CuentaValidador.validarOrganizacion(actual.organizacion),
            errorContrasena = CuentaValidador.validarContrasenaNueva(actual.contrasena),
            errorRepetir = CuentaValidador.validarConfirmacion(actual.contrasena, actual.repetirContrasena)
        )
        _estado.value = validado
        if (tieneErrores(validado)) {
            return
        }

        val datos = Registro(
            nombre = validado.nombre.trim(),
            correo = validado.correo.trim(),
            organizacion = validado.organizacion.trim(),
            contrasena = validado.contrasena
        )

        _estado.value = _estado.value.copy(enviando = true, errorEnvio = null)
        viewModelScope.launch {
            try {
                repository.registrar(datos)
                _estado.value = RegistroEstado(registroExitoso = true)
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    enviando = false,
                    errorEnvio = "No se pudo conectar con el servidor. Revisa tu conexión."
                )
            } catch (e: HttpException) {
                // 409 trae "Ya existe una cuenta con el correo ..." desde ms-usuarios.
                val mensaje = LectorErrores.mensaje(e, "No se pudo crear la cuenta (error ${e.code()}).")
                _estado.value = _estado.value.copy(enviando = false, errorEnvio = mensaje)
            }
        }
    }

    // La pantalla avisa que ya navegó al inicio.
    fun registroAtendido() {
        _estado.value = RegistroEstado()
    }

    private fun tieneErrores(estado: RegistroEstado): Boolean {
        return estado.errorNombre != null ||
                estado.errorCorreo != null ||
                estado.errorOrganizacion != null ||
                estado.errorContrasena != null ||
                estado.errorRepetir != null
    }
}
