package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.data.model.Usuario

// Lista de cuentas que administra el Administrador.
data class AdminUsuariosEstado(
    val cargando: Boolean = false,
    val usuarios: List<Usuario> = emptyList(),
    val error: String? = null,
    // Aviso para el Snackbar, ej. "Camila Rojas ahora es Equipo de vinculación." (null = nada)
    val mensaje: String? = null
)
