package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.data.remote.LectorErrores
import com.example.corpalivapp.data.repository.ProductoRepository
import com.example.corpalivapp.validacion.ProductoValidador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Formulario del Administrador para crear (POST) o editar (PUT) un producto de ms-productos.
// Misma idea que el formulario de colaboración: cada cambio se valida con ProductoValidador.
class FormularioProductoViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioProductoEstado())
    val formulario: StateFlow<FormularioProductoEstado> = _formulario.asStateFlow()

    // Al abrir la pantalla: producto = null para uno nuevo, o el producto a editar.
    fun iniciar(producto: Producto?) {
        if (producto == null) {
            _formulario.value = FormularioProductoEstado()
            return
        }
        var precio = ""
        if (producto.precio != null) {
            precio = producto.precio.toString()
        }
        _formulario.value = FormularioProductoEstado(
            nombre = producto.nombre,
            descripcion = producto.descripcion,
            precio = precio,
            categoria = producto.categoria,
            disponible = producto.disponible,
            idEditando = producto.id
        )
    }

    fun cambiarNombre(valor: String) {
        _formulario.value = _formulario.value.copy(
            nombre = valor,
            errorNombre = ProductoValidador.validarNombre(valor)
        )
    }

    fun cambiarDescripcion(valor: String) {
        _formulario.value = _formulario.value.copy(
            descripcion = valor,
            errorDescripcion = ProductoValidador.validarDescripcion(valor)
        )
    }

    fun cambiarPrecio(valor: String) {
        _formulario.value = _formulario.value.copy(
            precio = valor,
            errorPrecio = ProductoValidador.validarPrecio(valor)
        )
    }

    fun cambiarCategoria(valor: String) {
        _formulario.value = _formulario.value.copy(
            categoria = valor,
            errorCategoria = ProductoValidador.validarCategoria(valor)
        )
    }

    fun cambiarDisponible(valor: Boolean) {
        _formulario.value = _formulario.value.copy(disponible = valor)
    }

    // Valida todo; si está bien, crea o actualiza según haya idEditando.
    fun guardar() {
        val actual = _formulario.value
        val validado = actual.copy(
            errorNombre = ProductoValidador.validarNombre(actual.nombre),
            errorDescripcion = ProductoValidador.validarDescripcion(actual.descripcion),
            errorPrecio = ProductoValidador.validarPrecio(actual.precio),
            errorCategoria = ProductoValidador.validarCategoria(actual.categoria),
            errorEnvio = null
        )
        _formulario.value = validado
        if (tieneErrores(validado)) {
            return
        }

        val producto = crearProducto(validado)
        _formulario.value = validado.copy(guardando = true)
        viewModelScope.launch {
            try {
                val id = validado.idEditando
                if (id == null) {
                    repository.crear(producto)
                } else {
                    repository.actualizar(id, producto)
                }
                _formulario.value = _formulario.value.copy(guardando = false, guardado = true)
            } catch (e: IOException) {
                marcarErrorEnvio("No se pudo conectar con el servidor. El producto no se guardó.")
            } catch (e: HttpException) {
                // 403 = sin permiso; 400 = el servidor encontró datos inválidos.
                marcarErrorEnvio(LectorErrores.mensaje(e, "El servidor rechazó el producto (${e.code()})."))
            }
        }
    }

    // La pantalla avisa que ya volvió a la lista.
    fun guardadoAtendido() {
        _formulario.value = FormularioProductoEstado()
    }

    // Pasa los textos (ya validados) al objeto que viaja al servidor.
    // Precio vacío = null (a convenir). El id lo ignora el servidor al crear.
    private fun crearProducto(validado: FormularioProductoEstado): Producto {
        var precio: Int? = null
        val precioEscrito = validado.precio.trim()
        if (precioEscrito.isNotEmpty()) {
            precio = precioEscrito.toInt()
        }
        var id = 0L
        if (validado.idEditando != null) {
            id = validado.idEditando
        }
        return Producto(
            id = id,
            nombre = validado.nombre.trim(),
            descripcion = validado.descripcion.trim(),
            precio = precio,
            categoria = validado.categoria,
            disponible = validado.disponible
        )
    }

    private fun marcarErrorEnvio(mensaje: String) {
        _formulario.value = _formulario.value.copy(guardando = false, errorEnvio = mensaje)
    }

    private fun tieneErrores(estado: FormularioProductoEstado): Boolean {
        return estado.errorNombre != null ||
                estado.errorDescripcion != null ||
                estado.errorPrecio != null ||
                estado.errorCategoria != null
    }
}
