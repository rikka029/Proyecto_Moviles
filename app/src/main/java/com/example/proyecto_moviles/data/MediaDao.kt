package com.example.proyecto_moviles.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface MediaDao {
    @Query("SELECT * FROM media ORDER BY titulo COLLATE NOCASE")
    fun observarTodo(): Flow<List<MediaEntry>>
    @Insert suspend fun insertar(entry: MediaEntry)
    @Update suspend fun actualizar(entry: MediaEntry)
    @Delete suspend fun eliminar(entry: MediaEntry)
}
