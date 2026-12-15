package com.example.corpalivapp.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.local.AlmacenFotos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

// Foto de perfil: tomarla con la cámara, elegirla de la galería o quitarla.
// Va aparte de PerfilViewModel: este solo trabaja con el almacenamiento interno del teléfono,
// y aquel con ms-usuarios.
class FotoPerfilViewModel(
    private val almacen: AlmacenFotos
) : ViewModel() {

    private val _estado = MutableStateFlow(FotoPerfilEstado())
    val estado: StateFlow<FotoPerfilEstado> = _estado.asStateFlow()

    // Cuenta dueña de la foto (cada cuenta tiene su propio archivo).
    private var idUsuario = 0L

    // Al abrir "Mi perfil": muestra la foto guardada de esa cuenta, si tiene.
    fun cargar(idUsuario: Long) {
        this.idUsuario = idUsuario
        viewModelScope.launch {
            val foto = almacen.leer(idUsuario)
            _estado.value = FotoPerfilEstado(foto = foto)
        }
    }

    // La pantalla se la entrega a la app de cámara para que escriba ahí la foto.
    fun uriParaCamara(): Uri {
        return almacen.uriParaCamara()
    }

    // Respuesta de la cámara: exito = false si la persona volvió sin sacar la foto.
    fun fotoTomada(exito: Boolean) {
        if (!exito) {
            return
        }
        guardarDesde(almacen.uriParaCamara())
    }

    // Respuesta de la galería: null si la persona cerró el selector sin elegir.
    fun fotoElegida(imagen: Uri?) {
        if (imagen == null) {
            return
        }
        guardarDesde(imagen)
    }

    fun quitarFoto() {
        almacen.borrar(idUsuario)
        _estado.value = _estado.value.copy(foto = null, mensaje = "Foto de perfil eliminada.")
    }

    // La persona no dio el permiso de cámara: se explica cómo activarlo.
    fun permisoCamaraDenegado() {
        _estado.value = _estado.value.copy(
            mensaje = "Sin permiso de cámara. Actívalo en Ajustes o elige una foto de la galería."
        )
    }

    // La pantalla avisa que ya mostró el Snackbar.
    fun mensajeMostrado() {
        _estado.value = _estado.value.copy(mensaje = null)
    }

    private fun guardarDesde(origen: Uri) {
        _estado.value = _estado.value.copy(procesando = true)
        viewModelScope.launch {
            try {
                val foto = almacen.guardarDesde(idUsuario, origen)
                if (foto == null) {
                    _estado.value = _estado.value.copy(
                        procesando = false,
                        mensaje = "No se pudo leer la imagen. Prueba con otra."
                    )
                } else {
                    _estado.value = _estado.value.copy(
                        foto = foto,
                        procesando = false,
                        mensaje = "Foto de perfil actualizada."
                    )
                }
            } catch (e: IOException) {
                // Por ejemplo, el teléfono no tiene espacio para guardar el archivo.
                _estado.value = _estado.value.copy(
                    procesando = false,
                    mensaje = "No se pudo guardar la foto en el teléfono."
                )
            }
        }
    }
}
