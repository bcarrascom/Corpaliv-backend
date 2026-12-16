package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.RespuestaRecuperacion
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.errorHttpConMensaje
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas de la recuperación de contraseña (pedir código y confirmar). Se MOCKEA el repositorio.
class RecuperacionViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<UsuarioRepository>()
    private val correo = "camila.rojas@ejemplo.cl"

    // Deja el ViewModel en el paso 2, como si el servidor ya hubiera mandado el código.
    private fun enPaso2(): RecuperacionViewModel {
        coEvery { repositorio.solicitarRecuperacion(correo) } returns
                RespuestaRecuperacion("Te enviamos un código", "004821", 10)
        val viewModel = RecuperacionViewModel(repositorio)
        viewModel.cambiarCorreo(correo)
        viewModel.solicitarCodigo()
        return viewModel
    }

    private fun conDatosDePaso2(viewModel: RecuperacionViewModel) {
        viewModel.cambiarCodigo("004821")
        viewModel.cambiarContrasena("Nueva2026")
        viewModel.cambiarRepetirContrasena("Nueva2026")
    }

    // ---------- Paso 1 ----------

    @Test
    fun correoInvalidoNoPideCodigo() {
        val viewModel = RecuperacionViewModel(repositorio)
        viewModel.cambiarCorreo("camila@")

        viewModel.solicitarCodigo()

        assertEquals("Ingresa un correo válido, por ejemplo nombre@correo.cl", viewModel.estado.value.errorCorreo)
        coVerify(exactly = 0) { repositorio.solicitarRecuperacion(any()) }
    }

    @Test
    fun codigoRecibidoPasaAlPaso2() {
        val viewModel = enPaso2()

        val estado = viewModel.estado.value
        assertEquals("004821", estado.codigoRecibido)
        assertEquals(10, estado.minutosVigencia)
    }

    @Test
    fun correoSinCuentaMuestraElMensajeDelServidor() {
        coEvery { repositorio.solicitarRecuperacion(any()) } throws
                errorHttpConMensaje(400, "No hay una cuenta con ese correo")
        val viewModel = RecuperacionViewModel(repositorio)
        viewModel.cambiarCorreo("nadie@ejemplo.cl")

        viewModel.solicitarCodigo()

        assertEquals("No hay una cuenta con ese correo", viewModel.estado.value.errorEnvio)
        assertNull(viewModel.estado.value.codigoRecibido)
    }

    @Test
    fun pedirCodigoSinConexionMuestraMensajeDeConexion() {
        coEvery { repositorio.solicitarRecuperacion(any()) } throws IOException()
        val viewModel = RecuperacionViewModel(repositorio)
        viewModel.cambiarCorreo(correo)

        viewModel.solicitarCodigo()

        assertEquals(
            "No se pudo conectar con el servidor. Revisa tu conexión.",
            viewModel.estado.value.errorEnvio
        )
    }

    // ---------- Paso 2 ----------

    @Test
    fun camposDelPaso2SeValidanAlEscribir() {
        val viewModel = enPaso2()

        viewModel.cambiarCodigo("12a")
        viewModel.cambiarRepetirContrasena("Otra2026")
        viewModel.cambiarContrasena("Nueva2026")

        val estado = viewModel.estado.value
        assertEquals("El código tiene 6 números", estado.errorCodigo)
        assertEquals("Las contraseñas no coinciden", estado.errorRepetir)
    }

    @Test
    fun confirmarConErroresNoLlamaAlServidor() {
        val viewModel = enPaso2()

        viewModel.confirmar()

        assertEquals("Ingresa el código que te enviamos", viewModel.estado.value.errorCodigo)
        coVerify(exactly = 0) { repositorio.confirmarRecuperacion(any(), any(), any()) }
    }

    @Test
    fun confirmarConExitoTerminaLaRecuperacion() {
        coEvery { repositorio.confirmarRecuperacion(correo, "004821", "Nueva2026") } returns Unit
        val viewModel = enPaso2()
        conDatosDePaso2(viewModel)

        viewModel.confirmar()

        assertTrue(viewModel.estado.value.recuperada)
        coVerify { repositorio.confirmarRecuperacion(correo, "004821", "Nueva2026") }
    }

    @Test
    fun codigoVencidoMuestraElMensajeDelServidor() {
        coEvery { repositorio.confirmarRecuperacion(any(), any(), any()) } throws
                errorHttpConMensaje(400, "El código es incorrecto o ya venció")
        val viewModel = enPaso2()
        conDatosDePaso2(viewModel)

        viewModel.confirmar()

        assertEquals("El código es incorrecto o ya venció", viewModel.estado.value.errorEnvio)
    }

    @Test
    fun confirmarSinConexionMuestraMensajeDeConexion() {
        coEvery { repositorio.confirmarRecuperacion(any(), any(), any()) } throws IOException()
        val viewModel = enPaso2()
        conDatosDePaso2(viewModel)

        viewModel.confirmar()

        assertEquals(
            "No se pudo conectar con el servidor. Revisa tu conexión.",
            viewModel.estado.value.errorEnvio
        )
    }

    @Test
    fun volverAPedirCodigoConservaElCorreo() {
        val viewModel = enPaso2()

        viewModel.volverAPedirCodigo()

        assertEquals(RecuperacionEstado(correo = correo), viewModel.estado.value)
    }

    @Test
    fun recuperacionAtendidaDejaTodoVacio() {
        val viewModel = enPaso2()

        viewModel.recuperacionAtendida()

        assertEquals(RecuperacionEstado(), viewModel.estado.value)
    }
}
