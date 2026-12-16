package com.example.corpalivapp.viewmodel

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Programa
import com.example.corpalivapp.data.repository.ProgramaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ProgramasEstado(
    val cargando: Boolean = false,
    val programas: List<Programa> = emptyList(),
    val error: String? = null
)

class ProgramaViewModel(
    private val repository: ProgramaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(ProgramasEstado(cargando = true))
    val estado = _estado.asStateFlow()

    private val _errorFavoritos = MutableStateFlow<String?>(null)
    val errorFavoritos = _errorFavoritos.asStateFlow()

    val favoritos = repository.observarFavoritos()
        .map { it.toSet() }
        .catch { error ->
            if (error !is SQLException) throw error
            _errorFavoritos.value = "No se pudieron leer los favoritos."
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var carga: Job? = null

    fun cargarProgramas() {
        carga?.cancel()
        _estado.value = ProgramasEstado(cargando = true)
        carga = viewModelScope.launch {
            _estado.value = try {
                ProgramasEstado(programas = repository.obtenerPublicados())
            } catch (e: IOException) {
                ProgramasEstado(error = "No se pudo conectar con el servidor. Revisa tu conexión.")
            } catch (e: HttpException) {
                ProgramasEstado(error = "El servidor respondió con un error (${e.code()}).")
            }
        }
    }

    fun guardarFavorito(programaId: Long, favorito: Boolean) {
        viewModelScope.launch {
            try {
                repository.guardarFavorito(programaId, favorito)
                _errorFavoritos.value = null
            } catch (e: SQLException) {
                _errorFavoritos.value = "No se pudo actualizar el favorito."
            }
        }
    }
}
