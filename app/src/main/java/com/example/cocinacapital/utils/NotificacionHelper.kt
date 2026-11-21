package com.example.cocinacapital.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.cocinacapital.R
import java.util.Locale

object NotificacionHelper {
    const val CHANNEL_ID = "promociones_cocina_capital"
    const val CHANNEL_NAME = "Promociones Cercanas Cocina Capital"

    fun crearCanalNotificacion(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Notificaciones cuando estés cerca de un restaurante con ofertas"
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun enviarNotificacionPromocionCercana(
        context: Context,
        localNombre: String,
        distanciaKm: Double,
        montoAhorro: Int
    ) {
        crearCanalNotificacion(context)

        val textoDistancia = if (distanciaKm < 0.1) {
            "A menos de 100 m de tu ubicación"
        } else {
            val distFormateada = String.format(Locale.US, "%.1f", distanciaKm)
            "A solo $distFormateada km de tu ubicación"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🔥 ¡Gran Oportunidad cerca de ti!")
            .setContentText("$textoDistancia en $localNombre. ¡Ahorras $$montoAhorro!")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "📍 $textoDistancia de '$localNombre'.\n" +
                            "🎁 ¡Atención! Tienen una promoción activa con un descuento de $$montoAhorro.\n" +
                            "¡Es una excelente oportunidad para canjear tu ticket ahora!"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            val notificationId = (1000..9999).random()
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun enviarNotificacionPromocionZona(
        context: Context,
        zona: String,
        localNombre: String,
        distanciaKm: Double,
        montoAhorro: Int
    ) {
        crearCanalNotificacion(context)

        val textoDistancia = if (distanciaKm < 0.1) {
            "A menos de 100 m de tu ubicación"
        } else {
            val distFormateada = String.format(Locale.US, "%.1f", distanciaKm)
            "A solo $distFormateada km de tu ubicación"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("📍 Oferta destacada en $zona: $localNombre")
            .setContentText("$textoDistancia. ¡Ahorras $$montoAhorro!")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "🏙️ Ubicación confirmada: $zona\n" +
                            "🍽️ Local recomendado: '$localNombre' ($textoDistancia).\n" +
                            "🎁 Promoción destacada: ¡Ahorras $$montoAhorro en tu consumo!\n" +
                            "Toca para ver los detalles y canjear tu ticket."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            val notificationId = (1000..9999).random()
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}