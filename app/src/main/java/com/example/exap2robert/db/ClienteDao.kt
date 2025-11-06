// Archivo: db/ClienteDao.kt
package com.example.exap2robert.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cliente: Cliente)

    @Query("SELECT * FROM clientes ORDER BY nombreCompleto ASC")
    fun getAll(): Flow<List<Cliente>>
}
