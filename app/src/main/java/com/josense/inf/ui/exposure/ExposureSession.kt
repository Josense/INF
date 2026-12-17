package com.josense.inf.ui.exposure

internal class ExposureSession<K : Any>(private val threshold: Float) {
    init {
        require(threshold in 0f..1f) { "Exposure threshold must be in [0, 1]" }
    }

    private val reported = mutableSetOf<K>()

    fun hasReported(key: K) = key in reported

    /** 仅第一次达到阈值时返回曝光比例。 */
    fun record(key: K, visibleArea: Long, totalArea: Long): Float? {
        if (visibleArea <= 0 || totalArea <= 0) return null
        val ratio = visibleArea.coerceAtMost(totalArea).toFloat() / totalArea
        return if (ratio >= threshold && reported.add(key)) ratio else null
    }

    fun reset() = reported.clear()
}
