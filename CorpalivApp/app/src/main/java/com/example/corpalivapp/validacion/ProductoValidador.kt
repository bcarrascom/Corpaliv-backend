package com.example.corpalivapp.validacion

// Reglas del formulario de productos del Administrador (mismas que valida ms-productos).
// Cada función devuelve el mensaje de error, o null si el valor es válido.
object ProductoValidador {

    val CATEGORIAS = listOf("Producto", "Servicio")

    private const val LARGO_MAXIMO_NOMBRE = 100
    private const val LARGO_MAXIMO_DESCRIPCION = 500
    const val PRECIO_MAXIMO = 10_000_000

    fun validarNombre(nombre: String): String? {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) {
            return "El nombre es obligatorio"
        }
        if (limpio.length > LARGO_MAXIMO_NOMBRE) {
            return "El nombre no puede superar los $LARGO_MAXIMO_NOMBRE caracteres"
        }
        return null
    }

    fun validarDescripcion(descripcion: String): String? {
        val limpia = descripcion.trim()
        if (limpia.isEmpty()) {
            return "La descripción es obligatoria"
        }
        if (limpia.length > LARGO_MAXIMO_DESCRIPCION) {
            return "La descripción no puede superar los $LARGO_MAXIMO_DESCRIPCION caracteres"
        }
        return null
    }

    // El precio es opcional: vacío = "Precio a convenir" (servicios).
    fun validarPrecio(precio: String): String? {
        val limpio = precio.trim()
        if (limpio.isEmpty()) {
            return null
        }
        val soloNumeros = limpio.all { it.isDigit() }
        if (!soloNumeros) {
            return "Ingresa solo números, sin puntos ni signo $"
        }
        val numero = limpio.toIntOrNull()
        if (numero == null || numero > PRECIO_MAXIMO) {
            return "El precio no puede superar los $10.000.000"
        }
        return null
    }

    fun validarCategoria(categoria: String): String? {
        if (categoria.isEmpty()) {
            return "Elige una categoría"
        }
        if (categoria !in CATEGORIAS) {
            return "Categoría no válida"
        }
        return null
    }
}
