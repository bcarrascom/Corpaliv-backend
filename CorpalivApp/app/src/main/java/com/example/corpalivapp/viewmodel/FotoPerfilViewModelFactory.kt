package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.corpalivapp.data.local.AlmacenFotos

// Fábrica del ViewModel de la foto de perfil. Va aparte porque necesita el almacenamiento
// interno (AlmacenFotos), no la red ni la sesión.
class FotoPerfilViewModelFactory(
    private val almacen: AlmacenFotos
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FotoPerfilViewModel::class.java)) {
            return FotoPerfilViewModel(almacen) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
