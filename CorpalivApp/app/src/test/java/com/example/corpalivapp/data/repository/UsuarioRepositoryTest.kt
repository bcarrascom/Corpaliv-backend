package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.ActualizacionPerfil
import com.example.corpalivapp.data.model.CambioContrasena
import com.example.corpalivapp.data.model.CambioRol
import com.example.corpalivapp.data.model.ConfirmacionRecuperacion
import com.example.corpalivapp.data.model.InicioSesion
import com.example.corpalivapp.data.model.Registro
import com.example.corpalivapp.data.model.RespuestaRecuperacion
import com.example.corpalivapp.data.model.SolicitudRecuperacion
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.UsuarioApiService
import com.example.corpalivapp.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException

// Pruebas del repositorio de usuarios.
// Se MOCKEAN sus dos fuentes: la API de ms-usuarios (remota) y la sesión en DataStore (local).
// Se revisa que llame al endpoint correcto y que guarde o borre la sesión cuando corresponde.
class UsuarioRepositoryTest {

    private val camila = Usuario(3, "Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", "COLABORADOR")

    private val api = mockk<UsuarioApiService>()

    // relaxed: las funciones sin respuesta definida (guardar, cerrar) no hacen nada.
    private val sesion = mockk<SesionLocal>(relaxed = true)

    private fun crearRepositorio(): UsuarioRepository {
        return UsuarioRepository(api, sesion)
    }

    @Test
    fun laSesionActualVieneDelAlmacenamientoLocal() = runTest {
        every { sesion.usuario } returns flowOf(camila)

        val actual = crearRepositorio().sesionActual.first()

        assertEquals(camila, actual)
    }

    @Test
    fun registrarCreaLaCuentaYDejaLaSesionIniciada() = runTest {
        val datos = Registro("Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", "Clave2026")
        coEvery { api.registrar(datos) } returns camila

        val resultado = crearRepositorio().registrar(datos)

        assertEquals(camila, resultado)
        coVerify { sesion.guardar(camila) }
    }

    @Test
    fun iniciarSesionGuardaLaSesionSiElServidorAceptaLaContrasena() = runTest {
        coEvery { api.iniciarSesion(InicioSesion("camila.rojas@ejemplo.cl", "Clave2026")) } returns camila

        val resultado = crearRepositorio().iniciarSesion("camila.rojas@ejemplo.cl", "Clave2026")

        assertEquals(camila, resultado)
        coVerify { sesion.guardar(camila) }
    }

    @Test
    fun iniciarSesionConContrasenaIncorrectaNoGuardaNada() = runTest {
        coEvery { api.iniciarSesion(any()) } throws errorHttp(401)

        try {
            crearRepositorio().iniciarSesion("camila.rojas@ejemplo.cl", "otra")
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }
        coVerify(exactly = 0) { sesion.guardar(any()) }
    }

    @Test
    fun actualizarPerfilEnviaElIdComoSolicitanteYActualizaLaCopiaLocal() = runTest {
        val datos = ActualizacionPerfil("Camila Rojas", "Particular")
        val actualizada = camila.copy(organizacion = "Particular")
        coEvery { api.actualizarPerfil(3, 3, datos) } returns actualizada

        val resultado = crearRepositorio().actualizarPerfil(camila, datos)

        assertEquals(actualizada, resultado)
        coVerify { sesion.guardar(actualizada) }
    }

    @Test
    fun cambiarContrasenaEnviaLaActualYLaNueva() = runTest {
        coEvery { api.cambiarContrasena(3, 3, CambioContrasena("Vieja2026", "Nueva2026")) } just runs

        crearRepositorio().cambiarContrasena(camila, "Vieja2026", "Nueva2026")

        coVerify { api.cambiarContrasena(3, 3, CambioContrasena("Vieja2026", "Nueva2026")) }
    }

    @Test
    fun solicitarRecuperacionDevuelveElCodigoDelServidor() = runTest {
        val respuesta = RespuestaRecuperacion("Te enviamos un código", "004821", 10)
        coEvery { api.solicitarRecuperacion(SolicitudRecuperacion("camila.rojas@ejemplo.cl")) } returns respuesta

        val resultado = crearRepositorio().solicitarRecuperacion("camila.rojas@ejemplo.cl")

        assertEquals(respuesta, resultado)
    }

    @Test
    fun confirmarRecuperacionEnviaCorreoCodigoYContrasenaNueva() = runTest {
        val esperado = ConfirmacionRecuperacion("camila.rojas@ejemplo.cl", "004821", "Nueva2026")
        coEvery { api.confirmarRecuperacion(esperado) } just runs

        crearRepositorio().confirmarRecuperacion("camila.rojas@ejemplo.cl", "004821", "Nueva2026")

        coVerify { api.confirmarRecuperacion(esperado) }
    }

    @Test
    fun cerrarSesionBorraLaSesionLocal() = runTest {
        crearRepositorio().cerrarSesion()

        coVerify { sesion.cerrar() }
    }

    // ---------- Administración ----------

    private val admin = Usuario(1, "Andrea Morales", "admin@corpaliv.cl", "CORPALIV", "ADMINISTRADOR")

    @Test
    fun listarUsuariosEnviaElIdDelAdministrador() = runTest {
        every { sesion.usuario } returns flowOf(admin)
        coEvery { api.listar(1) } returns listOf(admin, camila)

        val resultado = crearRepositorio().listarUsuarios()

        assertEquals(listOf(admin, camila), resultado)
    }

    @Test
    fun cambiarRolArmaElCuerpoDelPatch() = runTest {
        every { sesion.usuario } returns flowOf(admin)
        val ascendida = camila.copy(rol = "VINCULACION")
        coEvery { api.cambiarRol(3, 1, CambioRol("VINCULACION")) } returns ascendida

        val resultado = crearRepositorio().cambiarRol(3, "VINCULACION")

        assertEquals(ascendida, resultado)
    }

    @Test
    fun eliminarUsuarioSinSesionEnviaElIdCero() = runTest {
        every { sesion.usuario } returns flowOf(null)
        coEvery { api.eliminar(3, 0) } just runs

        crearRepositorio().eliminarUsuario(3)

        coVerify { api.eliminar(3, 0) }
    }
}
