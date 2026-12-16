package com.example.corpalivapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.corpalivapp.data.local.CorpalivDatabase
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.repository.ClimaRepository
import com.example.corpalivapp.data.repository.ColaboracionRepository
import com.example.corpalivapp.data.repository.ProductoRepository
import com.example.corpalivapp.data.repository.ProgramaRepository

// Fábrica de los ViewModels de las secciones de la app.
// sesionLocal: el repositorio de colaboraciones la usa para enviar el id de la sesión.
class CorpalivViewModelFactory(
    private val database: CorpalivDatabase,
    private val sesionLocal: SesionLocal
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        return when {
            modelClass.isAssignableFrom(ProgramaViewModel::class.java) -> {
                val repository = ProgramaRepository(RetrofitClient.programaApi, database.programaFavoritoDao())
                ProgramaViewModel(repository) as T
            }

            modelClass.isAssignableFrom(ProductoViewModel::class.java) -> {
                val repository = ProductoRepository(RetrofitClient.productoApi, sesionLocal)
                ProductoViewModel(repository) as T
            }

            modelClass.isAssignableFrom(AdminProductosViewModel::class.java) -> {
                val repository = ProductoRepository(RetrofitClient.productoApi, sesionLocal)
                AdminProductosViewModel(repository) as T
            }

            modelClass.isAssignableFrom(FormularioProductoViewModel::class.java) -> {
                val repository = ProductoRepository(RetrofitClient.productoApi, sesionLocal)
                FormularioProductoViewModel(repository) as T
            }

            modelClass.isAssignableFrom(ColaboracionViewModel::class.java) -> {
                val repository = ColaboracionRepository(RetrofitClient.colaboracionApi, sesionLocal)
                ColaboracionViewModel(repository) as T
            }

            modelClass.isAssignableFrom(ClimaViewModel::class.java) -> {
                val repository = ClimaRepository(RetrofitClient.climaApi)
                ClimaViewModel(repository) as T
            }

            modelClass.isAssignableFrom(SolicitudesViewModel::class.java) -> {
                val repository = ColaboracionRepository(RetrofitClient.colaboracionApi, sesionLocal)
                SolicitudesViewModel(repository) as T
            }

            else -> throw IllegalArgumentException(
                "ViewModel desconocido: ${modelClass.name}"
            )
        }
    }
}