package com.josense.inf

import android.app.Application
import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import io.kotzilla.generated.monitoring

class INFApplication : Application() {

    override fun attachBaseContext(base: Context?) {
//        System.setProperty("kotlinx.coroutines.debug", "on")
//        System.setProperty("kotlinx.coroutines.stacktrace.recovery", "true")
        super.attachBaseContext(base)
    }
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@INFApplication)
            monitoring()
        }
    }
}