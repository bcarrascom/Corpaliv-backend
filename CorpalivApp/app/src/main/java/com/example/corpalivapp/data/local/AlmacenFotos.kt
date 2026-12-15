package com.example.corpalivapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

// Almacenamiento INTERNO de la foto de perfil: un archivo JPG por cuenta dentro de la carpeta
// privada de la app (filesDir/fotos). Ninguna otra app puede leerla y se borra al desinstalar.
// No se sube al servidor: es un dato de este teléfono, como la sesión.
class AlmacenFotos(private val context: Context) {

    // Tamaño máximo (en píxeles) del lado más largo: suficiente para un círculo de perfil
    // y evita guardar fotos de varios MB.
    private val ladoMaximo = 512

    private fun carpeta(): File {
        val carpeta = File(context.filesDir, "fotos")
        carpeta.mkdirs()
        return carpeta
    }

    private fun archivoPerfil(idUsuario: Long): File {
        return File(carpeta(), "perfil_$idUsuario.jpg")
    }

    // Dirección donde la app de cámara escribe la foto. La cámara es OTRA app, así que no puede
    // escribir en nuestra carpeta privada: FileProvider le presta un permiso temporal solo
    // para este archivo (configurado en el manifest y en res/xml/rutas_fotos.xml).
    fun uriParaCamara(): Uri {
        val archivo = File(carpeta(), "camara.jpg")
        return FileProvider.getUriForFile(context, context.packageName + ".fotos", archivo)
    }

    // Foto guardada de la cuenta, o null si no tiene.
    suspend fun leer(idUsuario: Long): Bitmap? {
        return withContext(Dispatchers.IO) {
            val archivo = archivoPerfil(idUsuario)
            if (archivo.exists()) {
                BitmapFactory.decodeFile(archivo.absolutePath)
            } else {
                null
            }
        }
    }

    // Lee la imagen de la cámara o de la galería, la achica, la endereza y la guarda como la
    // foto de la cuenta. Devuelve la foto guardada, o null si la imagen no se pudo leer.
    // Si falla la escritura del archivo lanza IOException.
    suspend fun guardarDesde(idUsuario: Long, origen: Uri): Bitmap? {
        return withContext(Dispatchers.IO) {
            val leida = leerAchicada(origen)
            if (leida == null) {
                null
            } else {
                val foto = enderezar(leida, origen)
                FileOutputStream(archivoPerfil(idUsuario)).use { salida ->
                    foto.compress(Bitmap.CompressFormat.JPEG, 90, salida)
                }
                foto
            }
        }
    }

    fun borrar(idUsuario: Long) {
        archivoPerfil(idUsuario).delete()
    }

    // Una foto de cámara puede medir 4000 px. Primero se leen solo las medidas y se calcula
    // cada cuántos píxeles tomar uno (inSampleSize), para no llenar la memoria del teléfono.
    private fun leerAchicada(origen: Uri): Bitmap? {
        val medidas = BitmapFactory.Options()
        medidas.inJustDecodeBounds = true
        context.contentResolver.openInputStream(origen).use { entrada ->
            BitmapFactory.decodeStream(entrada, null, medidas)
        }
        if (medidas.outWidth <= 0 || medidas.outHeight <= 0) {
            return null
        }

        var salto = 1
        while (medidas.outWidth / (salto * 2) >= ladoMaximo && medidas.outHeight / (salto * 2) >= ladoMaximo) {
            salto = salto * 2
        }
        val opciones = BitmapFactory.Options()
        opciones.inSampleSize = salto
        context.contentResolver.openInputStream(origen).use { entrada ->
            return BitmapFactory.decodeStream(entrada, null, opciones)
        }
    }

    // Las cámaras suelen guardar la foto "acostada" y anotan en los datos EXIF cuánto hay que
    // girarla. Sin esto, la foto aparecería de lado.
    private fun enderezar(foto: Bitmap, origen: Uri): Bitmap {
        var orientacion = ExifInterface.ORIENTATION_NORMAL
        context.contentResolver.openInputStream(origen).use { entrada ->
            if (entrada != null) {
                orientacion = ExifInterface(entrada).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }

        var grados = 0f
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_90) {
            grados = 90f
        }
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_180) {
            grados = 180f
        }
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_270) {
            grados = 270f
        }
        if (grados == 0f) {
            return foto
        }
        val giro = Matrix()
        giro.postRotate(grados)
        return Bitmap.createBitmap(foto, 0, 0, foto.width, foto.height, giro, true)
    }
}
