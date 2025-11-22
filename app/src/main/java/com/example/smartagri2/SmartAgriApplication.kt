package com.example.smartagri2

import android.app.Application

class SmartAgriApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}