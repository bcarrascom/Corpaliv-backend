package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Sesión de toda la app: la navegación lo usa para saber si hay alguien conectado y con qué rol.
class SesionViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    // Convierte el Flow de DataStore en un StateFlow que la UI puede leer.
    // Eagerly: empieza a leer apenas se crea el ViewModel. null = Visitante (sin sesión).
    val sesion: StateFlow<Usuario?> = repository.sesionActual.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    fun cerrarSesion() {
        viewModelScope.launch {
            repository.cerrarSesion()
        }
    }
}
