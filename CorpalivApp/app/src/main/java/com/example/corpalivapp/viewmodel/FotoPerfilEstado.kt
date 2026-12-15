package com.example.corpalivapp.viewmodel

import android.graphics.Bitmap

// Foto de perfil de la cuenta.
data class FotoPerfilEstado(
    // Foto guardada en el teléfono (null = sin foto; se muestra el ícono de la cuenta)
    val foto: Bitmap? = null,
    // true mientras se lee y guarda la imagen
    val procesando: Boolean = false,
    // Aviso para el Snackbar, ej. "Foto de perfil actualizada." (null = nada)
    val mensaje: String? = null
)
