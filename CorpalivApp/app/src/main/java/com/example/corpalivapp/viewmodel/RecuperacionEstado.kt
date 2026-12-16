package com.example.corpalivapp.viewmodel

// Recuperación de contraseña en dos pasos:
// 1) la persona escribe su correo y pide un código;
// 2) escribe el código recibido y su contraseña nueva.
data class RecuperacionEstado(
    val correo: String = "",
    val errorCorreo: String? = null,

    // Código que entregó el servidor (null = todavía no se pide). Con él se pasa al paso 2.
    val codigoRecibido: String? = null,
    val minutosVigencia: Int = 0,

    val codigo: String = "",
    val contrasena: String = "",
    val repetirContrasena: String = "",
    val errorCodigo: String? = null,
    val errorContrasena: String? = null,
    val errorRepetir: String? = null,

    val enviando: Boolean = false,
    val errorEnvio: String? = null,
    // true cuando la contraseña nueva quedó guardada
    val recuperada: Boolean = false
)
