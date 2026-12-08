package com.example.proyecto_moviles.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [MediaEntry::class], version = 1, exportSchema = false)
abstract class NekoDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
    companion object {
        @Volatile private var INSTANCE: NekoDatabase? = null
        fun obtener(context: Context): NekoDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, NekoDatabase::class.java, "neko_log.db")
                .build().also { INSTANCE = it }
        }
    }
}
