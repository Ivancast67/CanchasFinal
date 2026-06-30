package com.example.playreserve.data

import android.content.Context
import androidx.room.Room
import com.example.playreserve.data.local.AppDatabase
import com.example.playreserve.data.remote.RetrofitInstance

/**
 * GRAPH = un "armador" sencillo de dependencias (sin Hilt ni Koin, para que sea claro).
 * Para los estudiantes: crea UNA sola vez el repositorio (con Retrofit + Room)
 * y lo reutiliza en todos los ViewModel. Asi evitamos repetir codigo de configuracion.
 */
object Graph {

    @Volatile
    private var repositorio: PlayReserveRepository? = null

    fun repository(context: Context): PlayReserveRepository {
        return repositorio ?: synchronized(this) {
            repositorio ?: crear(context).also { repositorio = it }
        }
    }

    private fun crear(context: Context): PlayReserveRepository {
        val db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "playreserve.db"
        )   .fallbackToDestructiveMigration()
            .build()
        return PlayReserveRepository(RetrofitInstance.api, db.reservaDao())
    }
}
