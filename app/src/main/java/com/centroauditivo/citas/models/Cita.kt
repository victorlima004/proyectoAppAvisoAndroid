package com.centroauditivo.citas.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val titulo: String,
    val mensaje: String,
    val fecha: String,
    val hora: String,
    val timestamp: Long = System.currentTimeMillis()
)