package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.repository.UsuarioRepository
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

// Pruebas de "Usuarios y roles" del Administrador. Se MOCKEA el repositorio de usuarios.
class AdminUsuariosViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<UsuarioRepository>()
    private val admin = Usuario(1, "Andrea Morales", "admin@corpaliv.cl", "CORPALIV", "ADMINISTRADOR")
    private val camila = Usuario(3, "Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", "COLABORADOR")

    private fun conLista(): AdminUsuariosViewModel {
        coEvery { repositorio.listarUsuarios() } returns listOf(admin, camila)
        val viewModel = AdminUsuariosViewModel(repositorio)
        viewModel.cargar()
        return viewModel
    }

    @Test
    fun cargarMuestraLasCuentas() {
        val viewModel = conLista()

        val estado = viewModel.estado.value
        assertFalse(estado.cargando)
        assertEquals(listOf(admin, camila), estado.usuarios)
    }

    @Test
    fun cargarSinConexionOConErrorMuestraElMensaje() {
        coEvery { repositorio.listarUsuarios() } throws IOException()
        val viewModel = AdminUsuariosViewModel(repositorio)
        viewModel.cargar()
        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", viewModel.estado.value.error)

        coEvery { repositorio.listarUsuarios() } throws
                errorHttpConMensaje(403, "Esta acción es solo para administradores")
        viewModel.cargar()
        assertEquals("Esta acción es solo para administradores", viewModel.estado.value.error)
    }

    @Test
    fun cambiarRolActualizaLaCuentaEnLaLista() {
        val ascendida = camila.copy(rol = "VINCULACION")
        coEvery { repositorio.cambiarRol(3, "VINCULACION") } returns ascendida
        val viewModel = conLista()

        viewModel.cambiarRol(camila, "VINCULACION")

        val estado = viewModel.estado.value
        assertEquals(listOf(admin, ascendida), estado.usuarios)
        assertEquals("Camila Rojas ahora es Equipo de vinculación.", estado.mensaje)
    }

    @Test
    fun elegirElMismoRolNoLlamaAlServidor() {
        val viewModel = conLista()

        viewModel.cambiarRol(camila, "COLABORADOR")

        coVerify(exactly = 0) { repositorio.cambiarRol(any(), any()) }
    }

    @Test
    fun cambiarRolRechazadoMuestraElMensajeDelServidor() {
        coEvery { repositorio.cambiarRol(any(), any()) } throws
                errorHttpConMensaje(400, "No puedes cambiar tu propio rol")
        val viewModel = conLista()

        viewModel.cambiarRol(admin, "COLABORADOR")

        assertEquals("No puedes cambiar tu propio rol", viewModel.estado.value.mensaje)
    }

    @Test
    fun cambiarRolSinConexionAvisa() {
        coEvery { repositorio.cambiarRol(any(), any()) } throws IOException()
        val viewModel = conLista()

        viewModel.cambiarRol(camila, "ADMINISTRADOR")

        assertEquals("No se pudo cambiar el rol: sin conexión con el servidor.", viewModel.estado.value.mensaje)
    }

    @Test
    fun eliminarQuitaLaCuentaDeLaLista() {
        coEvery { repositorio.eliminarUsuario(3) } returns Unit
        val viewModel = conLista()

        viewModel.eliminar(camila)

        assertEquals(listOf(admin), viewModel.estado.value.usuarios)
        assertEquals("Cuenta de Camila Rojas eliminada.", viewModel.estado.value.mensaje)
    }

    @Test
    fun eliminarConErrorOSinConexionAvisa() {
        coEvery { repositorio.eliminarUsuario(any()) } throws errorHttp(500)
        val viewModel = conLista()
        viewModel.eliminar(camila)
        assertEquals("No se pudo eliminar (error 500).", viewModel.estado.value.mensaje)

        coEvery { repositorio.eliminarUsuario(any()) } throws IOException()
        viewModel.eliminar(camila)
        assertEquals("No se pudo eliminar: sin conexión con el servidor.", viewModel.estado.value.mensaje)

        viewModel.mensajeMostrado()
        assertNull(viewModel.estado.value.mensaje)
    }
}
