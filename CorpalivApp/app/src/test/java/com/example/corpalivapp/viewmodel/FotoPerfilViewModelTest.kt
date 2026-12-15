package com.example.corpalivapp.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.local.AlmacenFotos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// Pruebas de la foto de perfil.
// Se MOCKEA AlmacenFotos (archivos del teléfono) y también Uri y Bitmap: son clases de
// Android que no existen en una prueba unitaria, así que se usan objetos falsos.
class FotoPerfilViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val almacen = mockk<AlmacenFotos>(relaxed = true)
    private val uriCamara = mockk<Uri>()
    private val uriGaleria = mockk<Uri>()
    private val foto = mockk<Bitmap>()

    private fun crearViewModel(): FotoPerfilViewModel {
        every { almacen.uriParaCamara() } returns uriCamara
        coEvery { almacen.leer(3) } returns null
        val viewModel = FotoPerfilViewModel(almacen)
        viewModel.cargar(3)
        return viewModel
    }

    @Test
    fun cargarMuestraLaFotoGuardadaDeLaCuenta() {
        coEvery { almacen.leer(3) } returns foto
        val viewModel = FotoPerfilViewModel(almacen)

        viewModel.cargar(3)

        assertSame(foto, viewModel.estado.value.foto)
    }

    @Test
    fun cuentaSinFotoMuestraElIcono() {
        val viewModel = crearViewModel()

        assertNull(viewModel.estado.value.foto)
    }

    @Test
    fun fotoTomadaConLaCamaraSeGuardaYSeMuestra() {
        coEvery { almacen.guardarDesde(3, uriCamara) } returns foto
        val viewModel = crearViewModel()

        assertSame(uriCamara, viewModel.uriParaCamara())
        viewModel.fotoTomada(true)

        val estado = viewModel.estado.value
        assertSame(foto, estado.foto)
        assertFalse(estado.procesando)
        assertEquals("Foto de perfil actualizada.", estado.mensaje)
    }

    @Test
    fun siSeVuelveDeLaCamaraSinFotoNoSeGuardaNada() {
        val viewModel = crearViewModel()

        viewModel.fotoTomada(false)

        coVerify(exactly = 0) { almacen.guardarDesde(any(), any()) }
        assertNull(viewModel.estado.value.mensaje)
    }

    @Test
    fun fotoElegidaDeLaGaleriaSeGuarda() {
        coEvery { almacen.guardarDesde(3, uriGaleria) } returns foto
        val viewModel = crearViewModel()

        viewModel.fotoElegida(uriGaleria)

        assertSame(foto, viewModel.estado.value.foto)
    }

    @Test
    fun cerrarLaGaleriaSinElegirNoHaceNada() {
        val viewModel = crearViewModel()

        viewModel.fotoElegida(null)

        coVerify(exactly = 0) { almacen.guardarDesde(any(), any()) }
    }

    @Test
    fun imagenQueNoSePuedeLeerMuestraUnAviso() {
        coEvery { almacen.guardarDesde(3, uriGaleria) } returns null
        val viewModel = crearViewModel()

        viewModel.fotoElegida(uriGaleria)

        assertNull(viewModel.estado.value.foto)
        assertEquals("No se pudo leer la imagen. Prueba con otra.", viewModel.estado.value.mensaje)
    }

    @Test
    fun siNoSePuedeGuardarElArchivoMuestraUnAviso() {
        coEvery { almacen.guardarDesde(3, uriCamara) } throws IOException()
        val viewModel = crearViewModel()

        viewModel.fotoTomada(true)

        assertFalse(viewModel.estado.value.procesando)
        assertEquals("No se pudo guardar la foto en el teléfono.", viewModel.estado.value.mensaje)
    }

    @Test
    fun quitarFotoBorraElArchivoDeLaCuenta() {
        coEvery { almacen.leer(3) } returns foto
        val viewModel = FotoPerfilViewModel(almacen)
        viewModel.cargar(3)

        viewModel.quitarFoto()

        verify { almacen.borrar(3) }
        assertNull(viewModel.estado.value.foto)
        assertEquals("Foto de perfil eliminada.", viewModel.estado.value.mensaje)
    }

    @Test
    fun permisoDeCamaraDenegadoExplicaQueHacerYMensajeMostradoLoBorra() {
        val viewModel = crearViewModel()

        viewModel.permisoCamaraDenegado()
        assertTrue(viewModel.estado.value.mensaje!!.startsWith("Sin permiso de cámara"))

        viewModel.mensajeMostrado()
        assertNull(viewModel.estado.value.mensaje)
    }

    // ---------- Fábrica ----------

    private class ViewModelDesconocido : ViewModel()

    @Test
    fun laFabricaCreaElViewModelDeLaFoto() {
        val fabrica = FotoPerfilViewModelFactory(almacen)

        assertTrue(fabrica.create(FotoPerfilViewModel::class.java) is FotoPerfilViewModel)
    }

    @Test(expected = IllegalArgumentException::class)
    fun laFabricaRechazaOtrosViewModels() {
        FotoPerfilViewModelFactory(almacen).create(ViewModelDesconocido::class.java)
    }
}
