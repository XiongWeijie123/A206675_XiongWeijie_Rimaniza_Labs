package com.example.ecotrack

import android.app.Application
import com.example.ecotrack.data.local.EcoTrackDatabase
import com.example.ecotrack.repository.EcoRepository

/**
 * Lab 5 - Application class.
 *
 * This is where the Room database and the repository are created ONCE for the
 * whole process. Every ViewModel reaches them through the Application, so the
 * database singleton and the repository are easy to find - and easy to replace
 * with a fake in a test.
 */
class EcoTrackApplication : Application() {

    val database: EcoTrackDatabase by lazy { EcoTrackDatabase.getInstance(this) }

    val repository: EcoRepository by lazy { EcoRepository(database) }
}
