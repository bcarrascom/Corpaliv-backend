package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.data.model.Producto

// Lista de productos que administra el Administrador.
data class AdminProductosEstado(
    val cargando: Boolean = false,
    val productos: List<Producto> = emptyList(),
    // Error al cargar la lista (null = sin error)
    val error: String? = null,
    // Aviso para el Snackbar, ej. "Producto eliminado." (null = nada)
    val mensaje: String? = null
)
