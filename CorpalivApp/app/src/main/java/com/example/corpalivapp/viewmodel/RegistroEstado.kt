package com.example.corpalivapp.viewmodel

// Todo lo que la pantalla de registro necesita para dibujarse.
data class RegistroEstado(
    val nombre: String = "",
    val correo: String = "",
    val organizacion: String = "",
    val contrasena: String = "",
    val repetirContrasena: String = "",

    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorOrganizacion: String? = null,
    val errorContrasena: String? = null,
    val errorRepetir: String? = null,

    val enviando: Boolean = false,
    val errorEnvio: String? = null,
    // true cuando la cuenta quedó creada y la sesión iniciada
    val registroExitoso: Boolean = false
)
