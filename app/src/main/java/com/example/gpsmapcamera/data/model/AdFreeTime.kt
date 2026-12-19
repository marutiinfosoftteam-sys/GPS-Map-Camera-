package com.example.gpsmapcamera.data.model

import java.util.Locale

/** Rules of the "Remove Ads" option: one tap gives [MINUTES] minutes without ads. */
object AdFreeTime {
    const val MINUTES = 10
    const val DURATION_MS = MINUTES * 60_000L

    /**
     * Time left at [nowMs], 0 when ads may be shown. Never more than the full duration, so moving the
     * phone's clock back can't extend it.
     */
    fun remainingMs(untilMs: Long, nowMs: Long): Long = (untilMs - nowMs).coerceIn(0L, DURATION_MS)

    fun format(remainingMs: Long): String {
        val seconds = (remainingMs + 999L) / 1000L
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
    }
}
