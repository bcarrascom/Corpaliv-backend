package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.repository.UsuarioRepository
import com.example.corpalivapp.errorHttpConMensaje
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas de "Mi perfil": datos, contraseña y cerrar sesión. Se MOCKEA el repositorio.
class PerfilViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<UsuarioRepository>()
    private val camila = Usuario(3, "Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", "COLABORADOR")

    private fun perfilDeCamila(): PerfilViewModel {
        val viewModel = PerfilViewModel(repositorio)
        viewModel.iniciar(camila)
        return viewModel
    }

    private fun conContrasenasValidas(viewModel: PerfilViewModel) {
        viewModel.cambiarContrasenaActual("Vieja2026")
        viewModel.cambiarContrasenaNueva("Nueva2026")
        viewModel.cambiarRepetirContrasena("Nueva2026")
    }

    // ---------- Datos ----------

    @Test
    fun iniciarLlenaLosCamposConLaCuenta() {
        val estado = perfilDeCamila().estado.value

        assertEquals(camila, estado.usuario)
        assertEquals("Camila Rojas", estado.nombre)
        assertEquals("Empresa Ficticia SpA", estado.organizacion)
    }

    @Test
    fun sinCuentaCargadaNoGuardaNada() {
        val viewModel = PerfilViewModel(repositorio)

        viewModel.guardarPerfil()
        viewModel.guardarContrasena()

        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any()) }
        coVerify(exactly = 0) { repositorio.cambiarContrasena(any(), any(), any()) }
    }

    @Test
    fun datosInvalidosNoLlamanAlServidor() {
        val viewModel = perfilDeCamila()
        viewModel.cambiarNombre("C4")
        viewModel.cambiarOrganizacion("")

        viewModel.guardarPerfil()

        assertEquals("La organización es obligatoria", viewModel.estado.value.errorOrganizacion)
        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any()) }
    }

    @Test
    fun guardarPerfilConExitoActualizaLaCuentaYAvisa() {
        val actualizada = camila.copy(organizacion = "Particular")
        coEvery { repositorio.actualizarPerfil(camila, ActualizacionPerfil("Camila Rojas", "Particular")) } returns actualizada
        val viewModel = perfilDeCamila()
        viewModel.cambiarOrganizacion(" Particular ")

        viewModel.guardarPerfil()

        val estado = viewModel.estado.value
        assertEquals(actualizada, estado.usuario)
        assertFalse(estado.guardando)
        assertEquals("Perfil actualizado.", estado.mensaje)
    }

    @Test
    fun guardarPerfilSinConexionAvisa() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } throws IOException()
        val viewModel = perfilDeCamila()

        viewModel.guardarPerfil()

        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", viewModel.estado.value.mensaje)
    }

    @Test
    fun guardarPerfilRechazadoMuestraElMensajeDelServidor() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } throws
                errorHttpConMensaje(403, "Solo puedes modificar tu propia cuenta")
        val viewModel = perfilDeCamila()

        viewModel.guardarPerfil()

        assertEquals("Solo puedes modificar tu propia cuenta", viewModel.estado.value.mensaje)
    }

    // ---------- Contraseña ----------

    @Test
    fun camposDeContrasenaSeValidanAlEscribir() {
        val viewModel = perfilDeCamila()

        viewModel.cambiarContrasenaActual("")
        viewModel.cambiarRepetirContrasena("Nueva2026")
        viewModel.cambiarContrasenaNueva("Otra2026")

        val estado = viewModel.estado.value
        assertEquals("Ingresa tu contraseña", estado.errorActual)
        assertEquals("Las contraseñas no coinciden", estado.errorRepetir)
    }

    @Test
    fun contrasenasInvalidasNoLlamanAlServidor() {
        val viewModel = perfilDeCamila()

        viewModel.guardarContrasena()

        assertEquals("La contraseña es obligatoria", viewModel.estado.value.errorNueva)
        coVerify(exactly = 0) { repositorio.cambiarContrasena(any(), any(), any()) }
    }

    @Test
    fun cambiarContrasenaConExitoVaciaLosCampos() {
        coEvery { repositorio.cambiarContrasena(camila, "Vieja2026", "Nueva2026") } returns Unit
        val viewModel = perfilDeCamila()
        conContrasenasValidas(viewModel)

        viewModel.guardarContrasena()

        val estado = viewModel.estado.value
        assertEquals("", estado.contrasenaActual)
        assertEquals("", estado.contrasenaNueva)
        assertEquals("", estado.repetirContrasena)
        assertEquals("Contraseña actualizada.", estado.mensaje)
    }

    @Test
    fun contrasenaActualIncorrectaMuestraElMensajeDelServidor() {
        coEvery { repositorio.cambiarContrasena(any(), any(), any()) } throws
                errorHttpConMensaje(400, "La contraseña actual no es correcta")
        val viewModel = perfilDeCamila()
        conContrasenasValidas(viewModel)

        viewModel.guardarContrasena()

        assertEquals("La contraseña actual no es correcta", viewModel.estado.value.mensaje)
    }

    @Test
    fun cambiarContrasenaSinConexionAvisa() {
        coEvery { repositorio.cambiarContrasena(any(), any(), any()) } throws IOException()
        val viewModel = perfilDeCamila()
        conContrasenasValidas(viewModel)

        viewModel.guardarContrasena()

        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", viewModel.estado.value.mensaje)
    }

    // ---------- Sesión y mensajes ----------

    @Test
    fun cerrarSesionBorraLaSesionYAvisaALaPantalla() {
        coEvery { repositorio.cerrarSesion() } returns Unit
        val viewModel = perfilDeCamila()

        viewModel.cerrarSesion()

        assertTrue(viewModel.estado.value.sesionCerrada)
        coVerify { repositorio.cerrarSesion() }
    }

    @Test
    fun mensajeMostradoLoBorra() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } returns camila
        val viewModel = perfilDeCamila()
        viewModel.guardarPerfil()

        viewModel.mensajeMostrado()

        assertNull(viewModel.estado.value.mensaje)
    }
}
