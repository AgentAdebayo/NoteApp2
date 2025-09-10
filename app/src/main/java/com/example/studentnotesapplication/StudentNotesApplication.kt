package com.example.studentnotesapplication

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class StudentNotesApplication : Application() {
    
    @Inject
    lateinit var databaseInitializer: com.example.studentnotesapplication.data.util.DatabaseInitializer
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize database with sample data
        CoroutineScope(Dispatchers.IO).launch {
            try {
                println("StudentNotesApplication: Starting database initialization...")
                databaseInitializer.initializeDatabase()
                println("StudentNotesApplication: Database initialization completed successfully")
            } catch (e: Exception) {
                // Handle initialization error
                println("StudentNotesApplication: Database initialization failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}
