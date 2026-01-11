package com.example.reski

import android.app.Application
import com.google.firebase.FirebaseApp

class DaylioApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
