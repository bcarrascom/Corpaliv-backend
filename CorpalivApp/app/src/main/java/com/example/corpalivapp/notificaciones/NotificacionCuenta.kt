package com.example.corpalivapp.notificaciones

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.corpalivapp.R

// Notificación con el código de recuperación de contraseña.
// En una app publicada el código llegaría por correo; aquí la notificación simula ese correo.
// Usa el mismo permiso POST_NOTIFICATIONS que la confirmación de solicitudes.
object NotificacionCuenta {

    private const val ID_CANAL = "cuenta"
    private const val ID_NOTIFICACION = 2

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }
        // Importancia alta: el aviso aparece flotando arriba de la pantalla.
        val canal = NotificationChannel(
            ID_CANAL,
            "Cuenta",
            NotificationManager.IMPORTANCE_HIGH
        )
        canal.description = "Códigos para recuperar tu contraseña"

        val administrador = context.getSystemService(NotificationManager::class.java)
        administrador.createNotificationChannel(canal)
    }

    // Devuelve true si la notificación se mostró; false si falta el permiso
    // (en ese caso la pantalla muestra el código en un aviso).
    @SuppressLint("MissingPermission")
    fun mostrarCodigoRecuperacion(context: Context, codigo: String, minutos: Int): Boolean {
        if (!NotificacionColaboracion.tienePermiso(context)) {
            return false
        }
        val mensaje = "Tu código para recuperar la contraseña es $codigo. Vence en $minutos minutos."

        val constructor = NotificationCompat.Builder(context, ID_CANAL)
        constructor.setSmallIcon(R.drawable.ic_launcher_foreground)
        constructor.setContentTitle("Código de recuperación")
        constructor.setContentText(mensaje)
        constructor.setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
        constructor.setPriority(NotificationCompat.PRIORITY_HIGH)
        constructor.setAutoCancel(true)

        NotificationManagerCompat.from(context).notify(ID_NOTIFICACION, constructor.build())
        return true
    }
}
