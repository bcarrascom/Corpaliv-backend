package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.repository.UsuarioRepository

// Fábrica de los ViewModels de la cuenta (sesión, login, registro, recuperación y perfil).
// Va aparte de CorpalivViewModelFactory porque estos necesitan la sesión local (DataStore)
// en vez de la base de datos Room.
class CuentaViewModelFactory(
    private val sesionLocal: SesionLocal
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = UsuarioRepository(RetrofitClient.usuarioApi, sesionLocal)

        return when {
            modelClass.isAssignableFrom(SesionViewModel::class.java) -> {
                SesionViewModel(repository) as T
            }

            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(repository) as T
            }

            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> {
                RegistroViewModel(repository) as T
            }

            modelClass.isAssignableFrom(RecuperacionViewModel::class.java) -> {
                RecuperacionViewModel(repository) as T
            }

            modelClass.isAssignableFrom(PerfilViewModel::class.java) -> {
                PerfilViewModel(repository) as T
            }

            modelClass.isAssignableFrom(AdminUsuariosViewModel::class.java) -> {
                AdminUsuariosViewModel(repository) as T
            }

            else -> throw IllegalArgumentException(
                "ViewModel desconocido: ${modelClass.name}"
            )
        }
    }
}
