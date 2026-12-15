package com.example.corpalivapp.data.remote

import com.example.corpalivapp.data.model.RespuestaError
import com.google.gson.Gson
import retrofit2.HttpException

// Lee el mensaje que manda el servidor en una respuesta de error, por ejemplo
// { "mensaje": "Correo o contraseña incorrectos" }, para mostrárselo a la persona.
object LectorErrores {

    private val gson = Gson()

    // Si el cuerpo no se puede leer, devuelve el mensaje por defecto.
    fun mensaje(excepcion: HttpException, porDefecto: String): String {
        val respuesta = excepcion.response()
        if (respuesta == null) {
            return porDefecto
        }
        val cuerpo = respuesta.errorBody()
        if (cuerpo == null) {
            return porDefecto
        }
        try {
            val error = gson.fromJson(cuerpo.string(), RespuestaError::class.java)
            if (error == null) {
                return porDefecto
            }
            val mensaje = error.mensaje
            if (mensaje.isNullOrBlank()) {
                return porDefecto
            }
            return mensaje
        } catch (e: Exception) {
            // El cuerpo no era el JSON esperado (por ejemplo, una página de error).
            return porDefecto
        }
    }
}
