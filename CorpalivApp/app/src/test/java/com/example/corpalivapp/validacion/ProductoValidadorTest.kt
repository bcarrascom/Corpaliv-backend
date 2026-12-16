package com.example.corpalivapp.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas del validador del formulario de productos: lógica pura, sin mocks.
class ProductoValidadorTest {

    @Test
    fun nombreValidoNoTieneError() {
        assertNull(ProductoValidador.validarNombre("Velas aromáticas"))
    }

    @Test
    fun nombreVacioOMuyLargoDaError() {
        assertEquals("El nombre es obligatorio", ProductoValidador.validarNombre("  "))
        assertEquals(
            "El nombre no puede superar los 100 caracteres",
            ProductoValidador.validarNombre("a".repeat(101))
        )
    }

    @Test
    fun descripcionVaciaOMuyLargaDaError() {
        assertNull(ProductoValidador.validarDescripcion("Hechas a mano en el taller."))
        assertEquals("La descripción es obligatoria", ProductoValidador.validarDescripcion(""))
        assertEquals(
            "La descripción no puede superar los 500 caracteres",
            ProductoValidador.validarDescripcion("a".repeat(501))
        )
    }

    @Test
    fun precioVacioEsAConvenir() {
        assertNull(ProductoValidador.validarPrecio(""))
        assertNull(ProductoValidador.validarPrecio("6990"))
    }

    @Test
    fun precioConPuntosOSignosDaError() {
        assertEquals("Ingresa solo números, sin puntos ni signo $", ProductoValidador.validarPrecio("6.990"))
        assertEquals("Ingresa solo números, sin puntos ni signo $", ProductoValidador.validarPrecio("-5"))
    }

    @Test
    fun precioMuyAltoDaError() {
        assertEquals("El precio no puede superar los $10.000.000", ProductoValidador.validarPrecio("10000001"))
        // Más grande de lo que cabe en un Int: tampoco se acepta.
        assertEquals("El precio no puede superar los $10.000.000", ProductoValidador.validarPrecio("99999999999"))
    }

    @Test
    fun categoriaDebeSerProductoOServicio() {
        assertNull(ProductoValidador.validarCategoria("Servicio"))
        assertEquals("Elige una categoría", ProductoValidador.validarCategoria(""))
        assertEquals("Categoría no válida", ProductoValidador.validarCategoria("Otro"))
    }
}
