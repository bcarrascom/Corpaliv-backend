package com.example.corpalivapp.viewmodel

import com.example.corpalivapp.data.model.Usuario

// Pantalla "Mi perfil": dos formularios (datos y contraseña) más cerrar sesión.
data class PerfilEstado(
    // Cuenta con la sesión iniciada (null = todavía no se carga)
    val usuario: Usuario? = null,

    // Formulario de datos
    val nombre: String = "",
    val organizacion: String = "",
    val errorNombre: String? = null,
    val errorOrganizacion: String? = null,

    // Formulario de contraseña
    val contrasenaActual: String = "",
    val contrasenaNueva: String = "",
    val repetirContrasena: String = "",
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null,

    val guardando: Boolean = false,
    // Aviso para el Snackbar, ej. "Perfil actualizado" o un error del servidor (null = nada)
    val mensaje: String? = null,
    // true después de cerrar sesión (la pantalla vuelve al inicio)
    val sesionCerrada: Boolean = false
)
