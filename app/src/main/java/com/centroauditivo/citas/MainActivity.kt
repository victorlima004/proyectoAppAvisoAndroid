package com.centroauditivo.citas

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.centroauditivo.citas.database.AppDatabase
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    // --- RecyclerView para mostrar la lista de citas ---
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CitasAdapter
    // ----------------------------------------------------

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("Permisos", "Permiso concedido")
            obtenerToken()
        } else {
            Log.d("Permisos", "Permiso denegado")
            Toast.makeText(this, "Sin permiso no recibirás avisos", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        crearCanalNotificaciones()
        pedirPermisoNotificaciones()

        // --- NUEVO: Configurar la lista de citas ---
        configurarRecyclerView()
        observarCitas()
        // -------------------------------------------

        Log.d("MainActivity", "App iniciada")
    }

    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                obtenerToken()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            obtenerToken()
        }
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "citas_channel",
                "Citas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de citas"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun obtenerToken() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                Log.d("FCM_TOKEN", "✅ Token: $token")
            }
            .addOnFailureListener { e ->
                Log.e("FCM_TOKEN", "❌ Error al obtener token: ${e.message}")
            }
    }

    // --- NUEVO: Configurar el RecyclerView ---
    private fun configurarRecyclerView() {
        recyclerView = findViewById(R.id.recyclerViewCitas)
        adapter = CitasAdapter()

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    // --- NUEVO: Observar cambios en la base de datos ---
    private fun observarCitas() {
        val database = AppDatabase.getDatabase(applicationContext)
        database.citaDao().obtenerTodas().observe(this, Observer { citas ->
            Log.d("MainActivity", "Citas obtenidas: ${citas.size}")
            adapter.actualizarCitas(citas)
        })
    }
    // -------------------------------------------
}