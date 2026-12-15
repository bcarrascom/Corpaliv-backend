package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.data.repository.ProductoRepository
import com.example.corpalivapp.errorHttp
import com.example.corpalivapp.errorHttpConMensaje
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas de la administración de productos: lista, formulario (crear/editar) y eliminar.
// Se MOCKEA el repositorio de productos.
class AdminProductosViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<ProductoRepository>()
    private val velas = Producto(1, "Velas", "Artesanales", 6990, "Producto", true)
    private val taller = Producto(2, "Taller", "Para empresas", null, "Servicio", true)

    // ---------- Lista (AdminProductosViewModel) ----------

    @Test
    fun cargarMuestraLosProductos() {
        coEvery { repositorio.obtenerTodos() } returns listOf(velas, taller)
        val viewModel = AdminProductosViewModel(repositorio)

        viewModel.cargar()

        val estado = viewModel.estado.value
        assertFalse(estado.cargando)
        assertEquals(listOf(velas, taller), estado.productos)
    }

    @Test
    fun cargarSinConexionOConErrorMuestraElMensaje() {
        coEvery { repositorio.obtenerTodos() } throws IOException()
        val viewModel = AdminProductosViewModel(repositorio)
        viewModel.cargar()
        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", viewModel.estado.value.error)

        coEvery { repositorio.obtenerTodos() } throws errorHttp(500)
        viewModel.cargar()
        assertEquals("El servidor respondió con un error (500).", viewModel.estado.value.error)
    }

    @Test
    fun eliminarQuitaElProductoDeLaLista() {
        coEvery { repositorio.obtenerTodos() } returns listOf(velas, taller)
        coEvery { repositorio.eliminar(1) } returns Unit
        val viewModel = AdminProductosViewModel(repositorio)
        viewModel.cargar()

        viewModel.eliminar(velas)

        assertEquals(listOf(taller), viewModel.estado.value.productos)
        assertEquals("Producto eliminado.", viewModel.estado.value.mensaje)
    }

    @Test
    fun eliminarSinPermisoMuestraElMensajeDelServidor() {
        coEvery { repositorio.eliminar(any()) } throws
                errorHttpConMensaje(403, "Esta acción es solo para administradores")
        val viewModel = AdminProductosViewModel(repositorio)

        viewModel.eliminar(velas)

        assertEquals("Esta acción es solo para administradores", viewModel.estado.value.mensaje)
    }

    @Test
    fun eliminarSinConexionAvisaYMensajeMostradoLoBorra() {
        coEvery { repositorio.eliminar(any()) } throws IOException()
        val viewModel = AdminProductosViewModel(repositorio)

        viewModel.eliminar(velas)
        assertEquals("No se pudo eliminar: sin conexión con el servidor.", viewModel.estado.value.mensaje)

        viewModel.mensajeMostrado()
        assertNull(viewModel.estado.value.mensaje)
    }

    // ---------- Formulario (FormularioProductoViewModel) ----------

    private fun formularioValido(): FormularioProductoViewModel {
        val viewModel = FormularioProductoViewModel(repositorio)
        viewModel.iniciar(null)
        viewModel.cambiarNombre(" Jabones ")
        viewModel.cambiarDescripcion("Hechos a mano")
        viewModel.cambiarPrecio("3990")
        viewModel.cambiarCategoria("Producto")
        return viewModel
    }

    @Test
    fun iniciarConUnProductoLlenaLosCampos() {
        val viewModel = FormularioProductoViewModel(repositorio)

        viewModel.iniciar(taller)

        val formulario = viewModel.formulario.value
        assertEquals("Taller", formulario.nombre)
        assertEquals("", formulario.precio)   // null = a convenir
        assertEquals("Servicio", formulario.categoria)
        assertEquals(2L, formulario.idEditando)
    }

    @Test
    fun cadaCampoSeValidaAlEscribir() {
        val viewModel = FormularioProductoViewModel(repositorio)

        viewModel.cambiarNombre("")
        viewModel.cambiarDescripcion("")
        viewModel.cambiarPrecio("6.990")
        viewModel.cambiarCategoria("")
        viewModel.cambiarDisponible(false)

        val formulario = viewModel.formulario.value
        assertEquals("El nombre es obligatorio", formulario.errorNombre)
        assertEquals("La descripción es obligatoria", formulario.errorDescripcion)
        assertEquals("Ingresa solo números, sin puntos ni signo $", formulario.errorPrecio)
        assertEquals("Elige una categoría", formulario.errorCategoria)
        assertFalse(formulario.disponible)
    }

    @Test
    fun formularioConErroresNoLlamaAlServidor() {
        val viewModel = FormularioProductoViewModel(repositorio)

        viewModel.guardar()

        coVerify(exactly = 0) { repositorio.crear(any()) }
        coVerify(exactly = 0) { repositorio.actualizar(any(), any()) }
    }

    @Test
    fun productoNuevoSeCreaConLosDatosLimpios() {
        val esperado = Producto(0, "Jabones", "Hechos a mano", 3990, "Producto", true)
        coEvery { repositorio.crear(esperado) } returns esperado.copy(id = 9)
        val viewModel = formularioValido()

        viewModel.guardar()

        assertEquals(true, viewModel.formulario.value.guardado)
        coVerify { repositorio.crear(esperado) }
    }

    @Test
    fun productoEditadoSeActualizaYPrecioVacioViajaComoNull() {
        val esperado = taller.copy(descripcion = "Para colegios")
        coEvery { repositorio.actualizar(2, esperado) } returns esperado
        val viewModel = FormularioProductoViewModel(repositorio)
        viewModel.iniciar(taller)
        viewModel.cambiarDescripcion("Para colegios")

        viewModel.guardar()

        assertEquals(true, viewModel.formulario.value.guardado)
        coVerify { repositorio.actualizar(2, esperado) }
    }

    @Test
    fun guardarRechazadoMuestraElMensajeDelServidor() {
        coEvery { repositorio.crear(any()) } throws
                errorHttpConMensaje(403, "Esta acción es solo para administradores")
        val viewModel = formularioValido()

        viewModel.guardar()

        assertEquals("Esta acción es solo para administradores", viewModel.formulario.value.errorEnvio)
        assertFalse(viewModel.formulario.value.guardando)
    }

    @Test
    fun guardarSinConexionAvisa() {
        coEvery { repositorio.crear(any()) } throws IOException()
        val viewModel = formularioValido()

        viewModel.guardar()

        assertEquals(
            "No se pudo conectar con el servidor. El producto no se guardó.",
            viewModel.formulario.value.errorEnvio
        )
    }

    @Test
    fun guardadoAtendidoDejaElFormularioVacio() {
        coEvery { repositorio.crear(any()) } returns velas
        val viewModel = formularioValido()
        viewModel.guardar()

        viewModel.guardadoAtendido()

        assertEquals(FormularioProductoEstado(), viewModel.formulario.value)
    }
}
