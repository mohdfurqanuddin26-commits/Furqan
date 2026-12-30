package com.example.data

import java.util.Locale

sealed interface FreeWindowState {
    data object Ready : FreeWindowState
    data class Active(val remainingMs: Long, val resetsAtMs: Long) : FreeWindowState
    data class Cooldown(val resetsInMs: Long) : FreeWindowState
}

/**
 * Local preview representation of the Free plan rule:
 * "Free users get one 4-hour window every 24 hours, starting at their first message."
 *
 * NOTE: In production, this timer MUST be enforced on a trusted server to prevent device-clock tampering.
 */
object UsageWindowCalculator {
    const val ACTIVE_WINDOW_MS: Long = 4L * 60L * 60L * 1000L // 4 hours
    const val RESET_CYCLE_MS: Long = 24L * 60L * 60L * 1000L  // 24 hours

    fun calculateState(windowStartMillis: Long?, nowMillis: Long): FreeWindowState {
        if (windowStartMillis == null || windowStartMillis <= 0L) {
            return FreeWindowState.Ready
        }
        val elapsed = (nowMillis - windowStartMillis).coerceAtLeast(0L)
        return when {
            elapsed < ACTIVE_WINDOW_MS -> FreeWindowState.Active(
                remainingMs = ACTIVE_WINDOW_MS - elapsed,
                resetsAtMs = windowStartMillis + RESET_CYCLE_MS
            )
            elapsed < RESET_CYCLE_MS -> FreeWindowState.Cooldown(
                resetsInMs = RESET_CYCLE_MS - elapsed
            )
            else -> FreeWindowState.Ready
        }
    }

    fun formatDuration(ms: Long): String {
        val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
