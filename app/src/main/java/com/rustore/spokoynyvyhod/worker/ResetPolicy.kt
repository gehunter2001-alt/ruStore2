package com.rustore.spokoynyvyhod.worker

object ResetPolicy {
    fun shouldReset(lastResetDate: String?, currentDate: String): Boolean {
        if (lastResetDate.isNullOrBlank()) return true
        return lastResetDate != currentDate
    }
}
