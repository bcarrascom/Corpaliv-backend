package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Lista de productos del Administrador: cargar y eliminar. Crear y editar van en
// FormularioProductoViewModel, para que cada ViewModel tenga una sola responsabilidad.
class AdminProductosViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AdminProductosEstado(cargando = true))
    val estado: StateFlow<AdminProductosEstado> = _estado.asStateFlow()

    fun cargar() {
        _estado.value = _estado.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val productos = repository.obtenerTodos()
                _estado.value = _estado.value.copy(cargando = false, productos = productos)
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

    fun eliminar(producto: Producto) {
        viewModelScope.launch {
            try {
                repository.eliminar(producto.id)
                _estado.value = _estado.value.copy(
                    productos = sinProducto(producto.id),
                    mensaje = "Producto eliminado."
                )
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    mensaje = "No se pudo eliminar: sin conexión con el servidor."
                )
            } catch (e: HttpException) {
                // 403 trae "Esta acción es solo para administradores".
                _estado.value = _estado.value.copy(
                    mensaje = LectorErrores.mensaje(e, "No se pudo eliminar (error ${e.code()}).")
                )
            }
        }
    }

    // La pantalla avisa que ya mostró el Snackbar.
    fun mensajeMostrado() {
        _estado.value = _estado.value.copy(mensaje = null)
    }

    // Lista nueva igual a la actual, pero sin el producto eliminado.
    private fun sinProducto(id: Long): List<Producto> {
        val nuevaLista = mutableListOf<Producto>()
        for (producto in _estado.value.productos) {
            if (producto.id != id) {
                nuevaLista.add(producto)
            }
        }
        return nuevaLista
    }
}
