package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.Registro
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

// Pruebas del registro de cuentas. Se MOCKEA el repositorio (no hay servidor real).
class RegistroViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<UsuarioRepository>()
    private val nueva = Usuario(9, "Ana Prueba", "ana@prueba.cl", "Particular", "COLABORADOR")

    private fun registroCompleto(): RegistroViewModel {
        val viewModel = RegistroViewModel(repositorio)
        viewModel.cambiarNombre(" Ana Prueba ")
        viewModel.cambiarCorreo("ana@prueba.cl")
        viewModel.cambiarOrganizacion("Particular")
        viewModel.cambiarContrasena("Clave2026")
        viewModel.cambiarRepetirContrasena("Clave2026")
        return viewModel
    }

    @Test
    fun cadaCampoSeValidaAlEscribir() {
        val viewModel = RegistroViewModel(repositorio)

        viewModel.cambiarNombre("A1")
        viewModel.cambiarCorreo("ana@")
        viewModel.cambiarOrganizacion("")
        viewModel.cambiarContrasena("corta")

        val estado = viewModel.estado.value
        assertEquals("El nombre debe tener al menos 3 letras", estado.errorNombre)
        assertEquals("Ingresa un correo válido, por ejemplo nombre@correo.cl", estado.errorCorreo)
        assertEquals("La organización es obligatoria", estado.errorOrganizacion)
        assertEquals("Debe tener al menos 8 caracteres", estado.errorContrasena)
    }

    @Test
    fun cambiarLaContrasenaVuelveARevisarLaRepeticion() {
        val viewModel = RegistroViewModel(repositorio)
        viewModel.cambiarRepetirContrasena("Clave2026")

        viewModel.cambiarContrasena("Otra2026")
        assertEquals("Las contraseñas no coinciden", viewModel.estado.value.errorRepetir)

        viewModel.cambiarContrasena("Clave2026")
        assertNull(viewModel.estado.value.errorRepetir)
    }

    @Test
    fun formularioConErroresNoLlamaAlServidor() {
        val viewModel = RegistroViewModel(repositorio)

        viewModel.registrar()

        assertEquals("Repite la contraseña", viewModel.estado.value.errorRepetir)
        coVerify(exactly = 0) { repositorio.registrar(any()) }
    }

    @Test
    fun registroExitosoEnviaLosDatosLimpios() {
        val esperado = Registro("Ana Prueba", "ana@prueba.cl", "Particular", "Clave2026")
        coEvery { repositorio.registrar(esperado) } returns nueva
        val viewModel = registroCompleto()

        viewModel.registrar()

        assertTrue(viewModel.estado.value.registroExitoso)
        coVerify { repositorio.registrar(esperado) }
    }

    @Test
    fun correoYaRegistradoMuestraElMensajeDelServidor() {
        coEvery { repositorio.registrar(any()) } throws
                errorHttpConMensaje(409, "Ya existe una cuenta con el correo ana@prueba.cl")
        val viewModel = registroCompleto()

        viewModel.registrar()

        val estado = viewModel.estado.value
        assertFalse(estado.enviando)
        assertEquals("Ya existe una cuenta con el correo ana@prueba.cl", estado.errorEnvio)
    }

    @Test
    fun sinConexionMuestraMensajeDeConexion() {
        coEvery { repositorio.registrar(any()) } throws IOException()
        val viewModel = registroCompleto()

        viewModel.registrar()

        assertEquals(
            "No se pudo conectar con el servidor. Revisa tu conexión.",
            viewModel.estado.value.errorEnvio
        )
    }

    @Test
    fun registroAtendidoDejaElFormularioVacio() {
        coEvery { repositorio.registrar(any()) } returns nueva
        val viewModel = registroCompleto()
        viewModel.registrar()

        viewModel.registroAtendido()

        assertEquals(RegistroEstado(), viewModel.estado.value)
    }
}
