package com.example.corpalivapp.roles

import com.example.corpalivapp.data.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de los roles: lógica pura, sin mocks.
// Se revisa el polimorfismo: la misma pregunta (puedeVerPanel) tiene respuestas distintas según el rol.
class RolTest {

    private fun cuentaCon(rol: String): Usuario {
        return Usuario(1, "Ana Prueba", "ana@prueba.cl", "Particular", rol)
    }

    // ---------- De la sesión al Rol ----------

    @Test
    fun sinSesionEsVisitante() {
        assertEquals(Rol.Visitante, Rol.deUsuario(null))
    }

    @Test
    fun elTextoDelServidorSeConvierteEnSuRol() {
        assertEquals(Rol.Colaborador, Rol.deUsuario(cuentaCon("COLABORADOR")))
        assertEquals(Rol.Vinculacion, Rol.deUsuario(cuentaCon("VINCULACION")))
        assertEquals(Rol.Administrador, Rol.deUsuario(cuentaCon("ADMINISTRADOR")))
    }

    @Test
    fun unRolDesconocidoQuedaComoColaborador() {
        // Lo más restringido entre las cuentas: nunca da permisos de más.
        assertEquals(Rol.Colaborador, Rol.deUsuario(cuentaCon("OTRO")))
    }

    // ---------- Privilegios de cada rol ----------

    @Test
    fun visitanteNoTienePrivilegios() {
        assertFalse(Rol.Visitante.puedeEnviarSolicitudes())
        assertFalse(Rol.Visitante.puedeVerPanel())
        assertFalse(Rol.Visitante.puedeAdministrar())
    }

    @Test
    fun colaboradorSoloEnviaSolicitudes() {
        assertTrue(Rol.Colaborador.puedeEnviarSolicitudes())
        assertFalse(Rol.Colaborador.puedeVerPanel())
        assertFalse(Rol.Colaborador.puedeAdministrar())
    }

    @Test
    fun vinculacionAdemasVeElPanel() {
        assertTrue(Rol.Vinculacion.puedeEnviarSolicitudes())
        assertTrue(Rol.Vinculacion.puedeVerPanel())
        assertFalse(Rol.Vinculacion.puedeAdministrar())
    }

    @Test
    fun administradorTieneTodosLosPrivilegios() {
        assertTrue(Rol.Administrador.puedeEnviarSolicitudes())
        assertTrue(Rol.Administrador.puedeVerPanel())
        assertTrue(Rol.Administrador.puedeAdministrar())
    }

    @Test
    fun cadaRolTieneUnNombreParaMostrar() {
        assertEquals("Visitante", Rol.Visitante.nombreVisible)
        assertEquals("Colaborador", Rol.Colaborador.nombreVisible)
        assertEquals("Equipo de vinculación", Rol.Vinculacion.nombreVisible)
        assertEquals("Administrador", Rol.Administrador.nombreVisible)
    }
}
