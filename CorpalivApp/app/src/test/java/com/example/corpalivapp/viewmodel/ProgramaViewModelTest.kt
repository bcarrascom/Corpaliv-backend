package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.model.Programa
import com.example.corpalivapp.data.repository.ProgramaRepository
import com.example.corpalivapp.errorHttp
import io.mockk.coEvery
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

class ProgramaViewModelTest {
    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio = mockk<ProgramaRepository> {
        every { observarFavoritos() } returns flowOf(emptyList())
    }

    @Test
    fun muestraCargandoYDespuesLosProgramasPublicados() {
        val programas = listOf(Programa(1L, "Taller", "Formación laboral"))
        coEvery { repositorio.obtenerPublicados() } returns programas
        val viewModel = ProgramaViewModel(repositorio)

        assertTrue(viewModel.estado.value.cargando)
        viewModel.cargarProgramas()

        assertFalse(viewModel.estado.value.cargando)
        assertEquals(programas, viewModel.estado.value.programas)
        assertNull(viewModel.estado.value.error)
    }

    @Test
    fun sinConexionMuestraErrorYPermiteReintentar() {
        coEvery { repositorio.obtenerPublicados() } throws IOException()
        val viewModel = ProgramaViewModel(repositorio)

        viewModel.cargarProgramas()

        assertFalse(viewModel.estado.value.cargando)
        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión.", viewModel.estado.value.error)

        val programas = listOf(Programa(1L, "Taller", "Formación laboral"))
        coEvery { repositorio.obtenerPublicados() } returns programas
        viewModel.cargarProgramas()

        assertEquals(programas, viewModel.estado.value.programas)
        assertNull(viewModel.estado.value.error)
    }

    @Test
    fun errorHttpMuestraElCodigo() {
        coEvery { repositorio.obtenerPublicados() } throws errorHttp(503)
        val viewModel = ProgramaViewModel(repositorio)

        viewModel.cargarProgramas()

        assertFalse(viewModel.estado.value.cargando)
        assertTrue(viewModel.estado.value.programas.isEmpty())
        assertEquals("El servidor respondió con un error (503).", viewModel.estado.value.error)
    }
}
