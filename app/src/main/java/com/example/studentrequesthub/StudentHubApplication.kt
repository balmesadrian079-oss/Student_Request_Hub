package com.example.studentrequesthub

import android.app.Application
import com.example.studentrequesthub.data.AppContainer
import com.example.studentrequesthub.data.DefaultAppContainer

class StudentHubApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
