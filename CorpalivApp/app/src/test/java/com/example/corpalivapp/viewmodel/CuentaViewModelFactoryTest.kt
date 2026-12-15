package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.corpalivapp.ReglaDispatcherPrincipal
import com.example.corpalivapp.data.local.SesionLocal
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas de la fábrica de la cuenta: entrega el ViewModel correcto para cada pantalla.
// La sesión local se MOCKEA porque DataStore necesita un teléfono (Context) para funcionar.
class CuentaViewModelFactoryTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val sesionLocal = mockk<SesionLocal>(relaxed = true)
    private val fabrica = CuentaViewModelFactory(sesionLocal)

    @Test
    fun creaCadaViewModelDeLaCuenta() {
        every { sesionLocal.usuario } returns flowOf(null)

        assertTrue(fabrica.create(SesionViewModel::class.java) is SesionViewModel)
        assertTrue(fabrica.create(LoginViewModel::class.java) is LoginViewModel)
        assertTrue(fabrica.create(RegistroViewModel::class.java) is RegistroViewModel)
        assertTrue(fabrica.create(RecuperacionViewModel::class.java) is RecuperacionViewModel)
        assertTrue(fabrica.create(PerfilViewModel::class.java) is PerfilViewModel)
        assertTrue(fabrica.create(AdminUsuariosViewModel::class.java) is AdminUsuariosViewModel)
    }

    // Una clase cualquiera que la fábrica no conoce.
    private class ViewModelDesconocido : ViewModel()

    @Test(expected = IllegalArgumentException::class)
    fun viewModelDesconocidoLanzaError() {
        fabrica.create(ViewModelDesconocido::class.java)
    }
}
