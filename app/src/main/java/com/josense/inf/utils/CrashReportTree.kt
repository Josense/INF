package com.josense.inf.utils

import android.util.Log
import io.kotzilla.sdk.KotzillaSDK
import timber.log.Timber


/** A tree which logs important information for crash reporting.  */
class CrashReportTree: Timber.Tree() {
    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?
    ) {
        if (priority == Log.VERBOSE || priority == Log.DEBUG) return
        if (t != null && priority == Log.ERROR) {
            KotzillaSDK.logError(message, t)
        } else {
            KotzillaSDK.log(message)
        }
    }


}