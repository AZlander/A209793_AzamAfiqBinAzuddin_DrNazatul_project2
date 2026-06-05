package com.example.a209793_azamafiqbinazuddin_drnazatul_project2

import android.app.Application
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.AppContainer
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.AppDataContainer

/**
 * GroveApplication is a subclass of android.app.Application.
 *
 * Android creates exactly ONE instance of this class when the app launches,
 * and it stays alive for the whole app session — perfect for holding
 * app-wide objects like our database container.
 *
 * IMPORTANT:
 *   You must register this class in AndroidManifest.xml inside the <application> tag:
 *       android:name=".GroveApplication"
 *   Otherwise Android will use the default Application and our container won't exist.
 */
class GroveApplication : Application() {

    // 'late init' = we promise to initialize this before anyone uses it.
    // It's initialized in onCreate() below.
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Build the container once when the app starts.
        // Pass 'this' (the Application context) so the database knows where to live.
        container = AppDataContainer(this)
    }
}