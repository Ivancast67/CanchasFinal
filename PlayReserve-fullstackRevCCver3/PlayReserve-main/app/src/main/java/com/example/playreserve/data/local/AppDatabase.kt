package com.example.playreserve.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
/**
 * BASE DE DATOS LOCAL (Room)
 * Para los estudiantes: esta clase une todas las tablas (entities) y los DAO.
 * 'version = 1' es la version del esquema; sube de numero si cambias las tablas.
 */


@Database(
    entities = [ReservaEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reservaDao(): ReservaDao
}