package com.example.corpalivapp.viewmodel

// Todo lo que la pantalla de inicio de sesión necesita para dibujarse.
data class LoginEstado(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    // true mientras se espera al servidor (el botón se desactiva)
    val enviando: Boolean = false,
    // Error del servidor o de conexión (null = sin error)
    val errorEnvio: String? = null,
    // true cuando el servidor aceptó la contraseña y la sesión quedó guardada
    val ingresoExitoso: Boolean = false
)
