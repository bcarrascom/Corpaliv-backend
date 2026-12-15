package com.example.corpalivapp.viewmodel

// Formulario de producto del Administrador (crear o editar).
data class FormularioProductoEstado(
    // Lo que escribe la persona. El precio es texto: vacío = "a convenir".
    val nombre: String = "",
    val descripcion: String = "",
    val precio: String = "",
    val categoria: String = "",
    val disponible: Boolean = true,

    // Error de cada campo (null = sin error)
    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorPrecio: String? = null,
    val errorCategoria: String? = null,

    // Id del producto que se edita (null = producto nuevo)
    val idEditando: Long? = null,

    val guardando: Boolean = false,
    val errorEnvio: String? = null,
    // true cuando el servidor confirmó el guardado (la pantalla vuelve a la lista)
    val guardado: Boolean = false
)
