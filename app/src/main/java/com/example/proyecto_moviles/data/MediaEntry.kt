package com.example.proyecto_moviles.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "media")
data class MediaEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val tipo: String,
    val estado: String,
    val progreso: Int,
    val enColeccion: Boolean,
    val notas: String
)
