package cat.institut.dam.contactes

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object Notificacions {

    private const val CANAL = "contactes_carregats"

    @SuppressLint("MissingPermission")
    fun mostra(context: Context, quantitat: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL,
                context.getString(R.string.canal_notificacions),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }

        // si no hay permiso no se hace nada
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val notificacio = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(context.getString(R.string.notificacio_text, quantitat))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1, notificacio)
    }
}
