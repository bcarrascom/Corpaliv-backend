package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.local.ProgramaFavorito
import com.example.corpalivapp.data.local.ProgramaFavoritoDao
import com.example.corpalivapp.data.model.Programa
import com.example.corpalivapp.data.remote.ProgramaApiService
import com.example.corpalivapp.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class ProgramaRepositoryTest {
    private val api = mockk<ProgramaApiService>()
    private val dao = mockk<ProgramaFavoritoDao>(relaxUnitFun = true)
    private val repositorio = ProgramaRepository(api, dao)

    @Test
    fun devuelveLosProgramasPublicados() = runTest {
        val programas = listOf(Programa(1L, "Taller", "Formación laboral"))
        coEvery { api.listarPublicados() } returns programas

        assertEquals(programas, repositorio.obtenerPublicados())
    }

    @Test
    fun propagaElErrorDeConexion() = runTest {
        val error = IOException()
        coEvery { api.listarPublicados() } throws error

        assertSame(error, runCatching { repositorio.obtenerPublicados() }.exceptionOrNull())
    }

    @Test
    fun propagaElErrorHttp() = runTest {
        val error = errorHttp(503)
        coEvery { api.listarPublicados() } throws error

        assertSame(error, runCatching { repositorio.obtenerPublicados() }.exceptionOrNull())
    }

    @Test
    fun observaLosIdsGuardadosEnRoom() = runTest {
        every { dao.observarIds() } returns flowOf(listOf(5L))

        assertEquals(listOf(5L), repositorio.observarFavoritos().first())
    }

    @Test
    fun agregaYQuitaElFavoritoPorId() = runTest {
        repositorio.guardarFavorito(5L, true)
        repositorio.guardarFavorito(5L, false)

        coVerify(exactly = 1) { dao.insertar(ProgramaFavorito(5L)) }
        coVerify(exactly = 1) { dao.eliminar(ProgramaFavorito(5L)) }
    }
}
