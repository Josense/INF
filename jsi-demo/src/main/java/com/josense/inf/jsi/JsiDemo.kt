package com.josense.inf.jsi

import androidx.annotation.Keep

@Keep
object JsiDemo {
    init {
        System.loadLibrary("inf_jsi")
    }

    external fun run(a: Int, b: Int): Double
}
