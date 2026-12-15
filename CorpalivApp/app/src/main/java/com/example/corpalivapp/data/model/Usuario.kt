package com.example.corpalivapp.data.model

// Cuenta de una persona, tal como la devuelve ms-usuarios (nunca trae la contraseña).
// rol: "COLABORADOR", "VINCULACION" o "ADMINISTRADOR".
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val organizacion: String,
    val rol: String
)
