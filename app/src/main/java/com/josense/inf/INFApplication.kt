package com.josense.inf

import android.app.Application
import android.content.Context
import com.bytedance.rheatrace.RheaTrace3
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import io.kotzilla.generated.monitoring

class INFApplication : Application() {

    override fun attachBaseContext(base: Context?) {
//        System.setProperty("kotlinx.coroutines.debug", "on")
//        System.setProperty("kotlinx.coroutines.stacktrace.recovery", "true")
        super.attachBaseContext(base)
        // BTrace 初始化 When rhea-inhouse-noop is used, RheaTrace3.init() has empty implementation.
        RheaTrace3.init(base);
    }
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@INFApplication)
            monitoring()
        }
    }
}