package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.errorHttp
import com.example.corpalivapp.errorHttpConMensaje
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas del inicio de sesión y de la sesión de toda la app.
// Se MOCKEA el repositorio: así se simula que el servidor acepta, rechaza o no responde.
class LoginYSesionViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<UsuarioRepository>()
    private val camila = Usuario(3, "Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", "COLABORADOR")

    private fun loginConDatos(correo: String, contrasena: String): LoginViewModel {
        val viewModel = LoginViewModel(repositorio)
        viewModel.cambiarCorreo(correo)
        viewModel.cambiarContrasena(contrasena)
        return viewModel
    }

    // ---------- LoginViewModel ----------

    @Test
    fun correoInvalidoMuestraErrorAlEscribir() {
        val viewModel = LoginViewModel(repositorio)

        viewModel.cambiarCorreo("camila@")

        assertEquals("Ingresa un correo válido, por ejemplo nombre@correo.cl", viewModel.estado.value.errorCorreo)
    }

    @Test
    fun formularioVacioMuestraErroresYNoLlamaAlServidor() {
        val viewModel = LoginViewModel(repositorio)

        viewModel.iniciarSesion()

        val estado = viewModel.estado.value
        assertEquals("El correo es obligatorio", estado.errorCorreo)
        assertEquals("Ingresa tu contraseña", estado.errorContrasena)
        coVerify(exactly = 0) { repositorio.iniciarSesion(any(), any()) }
    }

    @Test
    fun ingresoExitosoEnviaElCorreoSinEspacios() {
        coEvery { repositorio.iniciarSesion("camila.rojas@ejemplo.cl", "Corpaliv2026") } returns camila
        val viewModel = loginConDatos(" camila.rojas@ejemplo.cl ", "Corpaliv2026")

        viewModel.iniciarSesion()

        assertTrue(viewModel.estado.value.ingresoExitoso)
        coVerify { repositorio.iniciarSesion("camila.rojas@ejemplo.cl", "Corpaliv2026") }
    }

    @Test
    fun contrasenaIncorrectaMuestraElMensajeDelServidor() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws
                errorHttpConMensaje(401, "Correo o contraseña incorrectos")
        val viewModel = loginConDatos("camila.rojas@ejemplo.cl", "otra")

        viewModel.iniciarSesion()

        val estado = viewModel.estado.value
        assertFalse(estado.enviando)
        assertFalse(estado.ingresoExitoso)
        assertEquals("Correo o contraseña incorrectos", estado.errorEnvio)
    }

    @Test
    fun errorHttpSinMensajeUsaElTextoPorDefecto() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws errorHttp(500)
        val viewModel = loginConDatos("camila.rojas@ejemplo.cl", "Corpaliv2026")

        viewModel.iniciarSesion()

        assertEquals("No se pudo iniciar sesión (error 500).", viewModel.estado.value.errorEnvio)
    }

    @Test
    fun sinConexionMuestraMensajeDeConexion() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws IOException()
        val viewModel = loginConDatos("camila.rojas@ejemplo.cl", "Corpaliv2026")

        viewModel.iniciarSesion()

        assertEquals(
            "No se pudo conectar con el servidor. Revisa tu conexión.",
            viewModel.estado.value.errorEnvio
        )
    }

    @Test
    fun ingresoAtendidoDejaElFormularioVacio() {
        coEvery { repositorio.iniciarSesion(any(), any()) } returns camila
        val viewModel = loginConDatos("camila.rojas@ejemplo.cl", "Corpaliv2026")
        viewModel.iniciarSesion()

        viewModel.ingresoAtendido()

        assertEquals(LoginEstado(), viewModel.estado.value)
    }

    // ---------- SesionViewModel ----------

    @Test
    fun sesionMuestraLaCuentaGuardadaEnElTelefono() {
        every { repositorio.sesionActual } returns flowOf(camila)

        val viewModel = SesionViewModel(repositorio)

        assertEquals(camila, viewModel.sesion.value)
    }

    @Test
    fun sinSesionGuardadaEsVisitante() {
        every { repositorio.sesionActual } returns flowOf(null)

        val viewModel = SesionViewModel(repositorio)

        assertNull(viewModel.sesion.value)
    }

    @Test
    fun cerrarSesionLePideAlRepositorioBorrarla() {
        every { repositorio.sesionActual } returns flowOf(camila)
        coEvery { repositorio.cerrarSesion() } returns Unit
        val viewModel = SesionViewModel(repositorio)

        viewModel.cerrarSesion()

        coVerify { repositorio.cerrarSesion() }
    }
}
