package com.example.corpalivapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.corpalivapp.data.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Archivo "sesion" de DataStore dentro del teléfono. "by preferencesDataStore" crea uno solo
// para toda la app (abrir dos a la vez sobre el mismo archivo da error).
private val Context.almacenSesion: DataStore<Preferences> by preferencesDataStore(name = "sesion")

// Almacenamiento LOCAL de la sesión iniciada: guarda la cuenta en el teléfono para que,
// al cerrar y abrir la app, la persona siga con su sesión sin volver a escribir la contraseña.
// Solo se guarda lo necesario (id, nombre, correo, organización, rol); la contraseña nunca.
// Los datos de negocio (solicitudes, productos, usuarios) siguen en los microservicios.
class SesionLocal(private val context: Context) {

    private val claveId = longPreferencesKey("id")
    private val claveNombre = stringPreferencesKey("nombre")
    private val claveCorreo = stringPreferencesKey("correo")
    private val claveOrganizacion = stringPreferencesKey("organizacion")
    private val claveRol = stringPreferencesKey("rol")

    // Flow: emite la sesión actual y vuelve a emitir cada vez que cambia. null = sin sesión.
    val usuario: Flow<Usuario?> = context.almacenSesion.data.map { datos ->
        leerUsuario(datos)
    }

    suspend fun guardar(usuario: Usuario) {
        context.almacenSesion.edit { datos ->
            datos[claveId] = usuario.id
            datos[claveNombre] = usuario.nombre
            datos[claveCorreo] = usuario.correo
            datos[claveOrganizacion] = usuario.organizacion
            datos[claveRol] = usuario.rol
        }
    }

    // Cerrar sesión: borra todo lo guardado.
    suspend fun cerrar() {
        context.almacenSesion.edit { datos ->
            datos.clear()
        }
    }

    private fun leerUsuario(datos: Preferences): Usuario? {
        val id = datos[claveId]
        if (id == null) {
            return null
        }
        return Usuario(
            id = id,
            nombre = datos[claveNombre] ?: "",
            correo = datos[claveCorreo] ?: "",
            organizacion = datos[claveOrganizacion] ?: "",
            rol = datos[claveRol] ?: ""
        )
    }
}
