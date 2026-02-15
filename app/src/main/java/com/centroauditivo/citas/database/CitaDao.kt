package com.centroauditivo.citas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.centroauditivo.citas.models.Cita

@Dao
interface CitaDao {

    @Insert
    suspend fun insertar(cita: Cita)

    @Query("SELECT * FROM citas ORDER BY timestamp DESC")
    fun obtenerTodas(): LiveData<List<Cita>>

    @Delete
    suspend fun eliminar(cita: Cita)
}