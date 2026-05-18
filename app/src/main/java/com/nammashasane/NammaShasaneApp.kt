package com.nammashasane

import android.app.Application
import org.osmdroid.config.Configuration

class NammaShasaneApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize OSMDroid configuration
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
    }
}
