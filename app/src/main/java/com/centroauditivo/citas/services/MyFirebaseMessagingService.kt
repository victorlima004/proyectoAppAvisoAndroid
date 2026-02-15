package com.centroauditivo.citas.services

import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import com.centroauditivo.citas.R
import com.centroauditivo.citas.database.AppDatabase
import com.centroauditivo.citas.models.Cita
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d("FCM", "Mensaje recibido: ${message.notification?.title}")

        val titulo = message.notification?.title ?: "Nueva cita"
        val cuerpo = message.notification?.body ?: ""
        val fecha = message.data["fecha"] ?: "Por confirmar"
        val hora = message.data["hora"] ?: "Por confirmar"

        guardarCita(titulo, cuerpo, fecha, hora)
        mostrarNotificacion(titulo, cuerpo)
    }

    private fun guardarCita(titulo: String, mensaje: String, fecha: String, hora: String) {
        val database = AppDatabase.getDatabase(applicationContext)
        val cita = Cita(
            titulo = titulo,
            mensaje = mensaje,
            fecha = fecha,
            hora = hora
        )

        CoroutineScope(Dispatchers.IO).launch {
            database.citaDao().insertar(cita)
            Log.d("FCM", "Cita guardada en BD")
        }
    }

    private fun mostrarNotificacion(titulo: String, mensaje: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(this, "citas_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}