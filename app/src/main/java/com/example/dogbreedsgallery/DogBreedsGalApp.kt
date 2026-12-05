package com.example.dogbreedsgallery
import android.app.Application

class DogBreedsGalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDependencies.init(this)
    }
}