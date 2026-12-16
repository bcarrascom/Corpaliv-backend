package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.CambioEstado
import com.example.corpalivapp.data.model.ClimaActual
import com.example.corpalivapp.data.model.Colaboracion
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.data.model.RespuestaClima
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.ClimaApiService
import com.example.corpalivapp.data.remote.ColaboracionApiService
import com.example.corpalivapp.data.remote.ProductoApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas de los repositorios.
// Se MOCKEA la interfaz de Retrofit (la API): no se llama a ningún servidor real.
// Se revisa que cada método del repositorio llame al endpoint correcto con los datos correctos.
class RepositoriosTest {

    private val solicitud = Colaboracion(
        id = 7,
        nombreContacto = "Ana Pérez",
        organizacion = "Empresa Demo",
        correo = "ana@ejemplo.cl",
        tipoColaboracion = "Alianza",
        cantidadPersonas = 3,
        fechaContacto = "15/12/2030",
        aceptaContacto = true
    )

    // Sesión iniciada de Ana (id 4): el repositorio de colaboraciones envía ese id en X-Usuario-Id.
    private val ana = Usuario(4, "Ana Pérez", "ana@ejemplo.cl", "Empresa Demo", "COLABORADOR")

    private fun sesionDe(usuario: Usuario?): SesionLocal {
        val sesion = mockk<SesionLocal>()
        every { sesion.usuario } returns flowOf(usuario)
        return sesion
    }

    // ---------- ProductoRepository ----------

    @Test
    fun productoRepositoryDevuelveLoQueEntregaLaApi() = runTest {
        val api = mockk<ProductoApiService>()
        val productos = listOf(Producto(1, "Velas", "Artesanales", 6990, "Producto", true))
        coEvery { api.listar() } returns productos

        val resultado = ProductoRepository(api, sesionDe(null)).obtenerTodos()

        assertEquals(productos, resultado)
    }

    @Test
    fun crearEditarYEliminarProductoEnvianElIdDeLaSesion() = runTest {
        val api = mockk<ProductoApiService>()
        val velas = Producto(1, "Velas", "Artesanales", 6990, "Producto", true)
        coEvery { api.crear(4, velas) } returns velas
        coEvery { api.actualizar(4, 1, velas) } returns velas
        coEvery { api.eliminar(4, 1) } returns Unit
        val repositorio = ProductoRepository(api, sesionDe(ana))

        repositorio.crear(velas)
        repositorio.actualizar(1, velas)
        repositorio.eliminar(1)

        coVerify { api.crear(4, velas) }
        coVerify { api.actualizar(4, 1, velas) }
        coVerify { api.eliminar(4, 1) }
    }

    @Test
    fun productoSinSesionEnviaElIdCero() = runTest {
        val api = mockk<ProductoApiService>()
        coEvery { api.eliminar(0, 1) } returns Unit

        ProductoRepository(api, sesionDe(null)).eliminar(1)

        coVerify { api.eliminar(0, 1) }
    }

    // ---------- ColaboracionRepository ----------

    @Test
    fun obtenerTodasPideLaListaSinFiltrarPorCorreoConElIdDeLaSesion() = runTest {
        val api = mockk<ColaboracionApiService>()
        coEvery { api.listar(4, null) } returns listOf(solicitud)

        val resultado = ColaboracionRepository(api, sesionDe(ana)).obtenerTodas()

        assertEquals(listOf(solicitud), resultado)
        coVerify { api.listar(4, null) }
    }

    @Test
    fun obtenerPorCorreoEnviaElCorreoComoFiltro() = runTest {
        val api = mockk<ColaboracionApiService>()
        coEvery { api.listar(4, "ana@ejemplo.cl") } returns listOf(solicitud)

        ColaboracionRepository(api, sesionDe(ana)).obtenerPorCorreo("ana@ejemplo.cl")

        coVerify { api.listar(4, "ana@ejemplo.cl") }
    }

    @Test
    fun sinSesionEnviaElIdCeroYElServidorDecide() = runTest {
        val api = mockk<ColaboracionApiService>()
        coEvery { api.listar(ColaboracionRepository.SIN_SESION, null) } returns emptyList()

        ColaboracionRepository(api, sesionDe(null)).obtenerTodas()

        coVerify { api.listar(0, null) }
    }

    @Test
    fun crearActualizarYEliminarLlamanAlEndpointCorrecto() = runTest {
        val api = mockk<ColaboracionApiService>()
        coEvery { api.crear(4, solicitud) } returns solicitud
        coEvery { api.actualizar(4, 7, solicitud) } returns solicitud
        coEvery { api.eliminar(4, 7) } returns Unit
        val repositorio = ColaboracionRepository(api, sesionDe(ana))

        repositorio.crear(solicitud)
        repositorio.actualizar(7, solicitud)
        repositorio.eliminar(7)

        coVerify { api.crear(4, solicitud) }
        coVerify { api.actualizar(4, 7, solicitud) }
        coVerify { api.eliminar(4, 7) }
    }

    @Test
    fun cambiarEstadoArmaElCuerpoDelPatch() = runTest {
        val api = mockk<ColaboracionApiService>()
        val cerrada = solicitud.copy(estado = "Cerrada")
        coEvery { api.cambiarEstado(4, 7, CambioEstado("Cerrada")) } returns cerrada

        val resultado = ColaboracionRepository(api, sesionDe(ana)).cambiarEstado(7, "Cerrada")

        assertEquals("Cerrada", resultado.estado)
        coVerify { api.cambiarEstado(4, 7, CambioEstado("Cerrada")) }
    }

    // ---------- ClimaRepository ----------

    @Test
    fun climaRepositoryPideLasCoordenadasDeLaSedeYDevuelveElClimaActual() = runTest {
        val api = mockk<ClimaApiService>()
        val actual = ClimaActual("2030-01-01T12:00", 21.4, 0, 9.8)
        coEvery {
            api.obtenerClimaActual(
                ClimaRepository.LATITUD_SEDE,
                ClimaRepository.LONGITUD_SEDE,
                "temperature_2m,weather_code,wind_speed_10m",
                "America/Santiago"
            )
        } returns RespuestaClima(actual)

        val resultado = ClimaRepository(api).obtenerClimaSede()

        assertEquals(actual, resultado)
    }
}
