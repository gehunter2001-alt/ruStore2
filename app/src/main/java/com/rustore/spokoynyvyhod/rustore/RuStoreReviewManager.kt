package com.rustore.spokoynyvyhod.rustore

import android.content.Context

class RuStoreReviewManager(private val context: Context) {
    suspend fun requestReviewIfEligible(successDays: Int): Boolean {
        if (successDays < 3) return false
        // Точка интеграции RuStore SDK (app review)
        return false
    }
}
