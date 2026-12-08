package com.example.proyecto_moviles.data
class MediaRepository(private val dao: MediaDao) {
    val media = dao.observarTodo()
    suspend fun guardar(entry: MediaEntry) {
        if (entry.id == 0) dao.insertar(entry) else dao.actualizar(entry)
    }
    suspend fun eliminar(entry: MediaEntry) = dao.eliminar(entry)
}
