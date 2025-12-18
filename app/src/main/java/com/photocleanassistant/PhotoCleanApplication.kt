package com.photocleanassistant

import android.app.Application
import androidx.room.Room
import com.photocleanassistant.data.local.AppDatabase
import com.photocleanassistant.data.repository.PhotoRepository

class PhotoCleanApplication : Application() {

    // Dependency Injection (Simplified for now)
    lateinit var database: AppDatabase
    lateinit var repository: PhotoRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "photoclean_db"
        ).build()
        
        repository = PhotoRepository(database.mediaDao())
    }
}
