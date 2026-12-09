package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.CarePointRepository
import com.example.data.firebase.FirebaseAuthManager
import com.example.data.firebase.FirebaseFirestoreManager
import com.example.data.local.CarePointDatabase
import com.example.ui.components.CarePointImageLoader
import com.google.firebase.FirebaseApp

class CarePointApplication : Application(), ImageLoaderFactory {

    val database: CarePointDatabase by lazy {
        CarePointDatabase.getDatabase(this)
    }

    val firestoreManager: FirebaseFirestoreManager by lazy {
        ensureFirebaseInitialized()
        FirebaseFirestoreManager(this)
    }

    val authManager: FirebaseAuthManager by lazy {
        ensureFirebaseInitialized()
        FirebaseAuthManager()
    }

    val repository: CarePointRepository by lazy {
        CarePointRepository(database, firestoreManager, authManager)
    }

    override fun onCreate() {
        super.onCreate()
        ensureFirebaseInitialized()
    }

    override fun newImageLoader(): ImageLoader = CarePointImageLoader.get(this)

    private fun ensureFirebaseInitialized() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
    }
}
