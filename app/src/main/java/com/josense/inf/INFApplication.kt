package com.josense.inf

import android.app.Application
import android.content.Context
import com.bytedance.rheatrace.RheaTrace3
import com.github.moduth.blockcanary.BlockCanary
import com.github.moduth.blockcanary.BlockCanaryContext
import com.josense.inf.utils.CrashReportTree
import io.kotzilla.generated.monitoring
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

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
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashReportTree())
        }
        BlockCanary.install(this, BlockCanaryContext()).start()
        startKoin {
            androidContext(this@INFApplication)
            monitoring()
        }
    }
}