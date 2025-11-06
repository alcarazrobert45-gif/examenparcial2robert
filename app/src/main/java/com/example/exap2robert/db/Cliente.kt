// Archivo: db/Cliente.kt
package com.example.exap2robert.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clientes")
data class Cliente(
    @PrimaryKey
    val ci: String,
    val nombreCompleto: String,
    val direccion: String,
    val telefono: String
)
