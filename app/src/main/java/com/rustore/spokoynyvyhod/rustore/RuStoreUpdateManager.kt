package com.rustore.spokoynyvyhod.rustore

import android.content.Context

class RuStoreUpdateManager(private val context: Context) {
    suspend fun checkForUpdates(): UpdateState {
        // Точка интеграции RuStore SDK (in-app updates)
        return UpdateState.NotAvailable
    }
}

sealed interface UpdateState {
    data object NotAvailable : UpdateState
    data class Available(val versionName: String) : UpdateState
}
