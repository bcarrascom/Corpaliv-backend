package com.example.corpalivapp.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas del validador de los formularios de cuenta: lógica pura, sin mocks.
class CuentaValidadorTest {

    // ---------- Reglas compartidas con el formulario de colaboración ----------

    @Test
    fun nombreCorreoYOrganizacionUsanLasMismasReglasDelFormulario() {
        assertNull(CuentaValidador.validarNombre("Camila Rojas"))
        assertEquals("El nombre es obligatorio", CuentaValidador.validarNombre(""))
        assertNull(CuentaValidador.validarCorreo("camila@ejemplo.cl"))
        assertEquals("El correo es obligatorio", CuentaValidador.validarCorreo(" "))
        assertNull(CuentaValidador.validarOrganizacion("Particular"))
        assertEquals("La organización es obligatoria", CuentaValidador.validarOrganizacion(""))
    }

    // ---------- Contraseña del login ----------

    @Test
    fun contrasenaIngresadaSoloDebeVenir() {
        assertEquals("Ingresa tu contraseña", CuentaValidador.validarContrasenaIngresada(""))
        // En el login no se exige el formato: lo decide el servidor.
        assertNull(CuentaValidador.validarContrasenaIngresada("abc"))
    }

    // ---------- Contraseña nueva ----------

    @Test
    fun contrasenaNuevaValidaNoTieneError() {
        assertNull(CuentaValidador.validarContrasenaNueva("Corpaliv2026"))
    }

    @Test
    fun contrasenaNuevaVaciaEsObligatoria() {
        assertEquals("La contraseña es obligatoria", CuentaValidador.validarContrasenaNueva(""))
    }

    @Test
    fun contrasenaNuevaCortaDaError() {
        assertEquals("Debe tener al menos 8 caracteres", CuentaValidador.validarContrasenaNueva("Abc123"))
    }

    @Test
    fun contrasenaNuevaSinNumerosOSinLetrasDaError() {
        assertEquals("Debe tener letras y números", CuentaValidador.validarContrasenaNueva("SoloLetras"))
        assertEquals("Debe tener letras y números", CuentaValidador.validarContrasenaNueva("12345678"))
    }

    // ---------- Confirmación ----------

    @Test
    fun confirmacionVaciaPideRepetir() {
        assertEquals("Repite la contraseña", CuentaValidador.validarConfirmacion("Clave2026", ""))
    }

    @Test
    fun confirmacionDistintaDaError() {
        assertEquals(
            "Las contraseñas no coinciden",
            CuentaValidador.validarConfirmacion("Clave2026", "Clave2027")
        )
    }

    @Test
    fun confirmacionIgualNoTieneError() {
        assertNull(CuentaValidador.validarConfirmacion("Clave2026", "Clave2026"))
    }

    // ---------- Código de recuperación ----------

    @Test
    fun codigoValidoNoTieneError() {
        assertNull(CuentaValidador.validarCodigo(" 004821 "))
    }

    @Test
    fun codigoVacioEsObligatorio() {
        assertEquals("Ingresa el código que te enviamos", CuentaValidador.validarCodigo(""))
    }

    @Test
    fun codigoConLetrasOLargoDistintoDaError() {
        assertEquals("El código tiene 6 números", CuentaValidador.validarCodigo("12a456"))
        assertEquals("El código tiene 6 números", CuentaValidador.validarCodigo("12345"))
    }
}
