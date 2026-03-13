package com.rustore.spokoynyvyhod.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rustore.spokoynyvyhod.data.repository.TaskRepository
import com.rustore.spokoynyvyhod.data.repository.UserPreferencesStore
import com.rustore.spokoynyvyhod.di.ServiceLocator
import com.rustore.spokoynyvyhod.domain.AppTheme
import com.rustore.spokoynyvyhod.domain.HistoryItem
import com.rustore.spokoynyvyhod.domain.ReminderSettings
import com.rustore.spokoynyvyhod.domain.TaskItem
import com.rustore.spokoynyvyhod.notifications.ReminderScheduler
import com.rustore.spokoynyvyhod.rustore.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val tasks: List<TaskItem> = emptyList(),
    val history: List<HistoryItem> = emptyList(),
    val onboardingDone: Boolean = false,
    val reminder: ReminderSettings = ReminderSettings(),
    val theme: AppTheme = AppTheme.SYSTEM,
    val doneMessageVisible: Boolean = false,
    val updateState: UpdateState = UpdateState.NotAvailable
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository = ServiceLocator.repository(application)
    private val prefs: UserPreferencesStore = ServiceLocator.prefs(application)

    private val doneMessage = MutableStateFlow(false)
    private val updateState = MutableStateFlow<UpdateState>(UpdateState.NotAvailable)

    val uiState: StateFlow<AppUiState> = combine(
        repository.observeTasks(),
        repository.observeHistory(),
        prefs.onboardingDone,
        prefs.reminder,
        prefs.theme,
        doneMessage,
        updateState
    ) { tasks, history, onboardingDone, reminder, theme, doneVisible, update ->
        AppUiState(tasks, history, onboardingDone, reminder, theme, doneVisible, update)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    init {
        viewModelScope.launch {
            repository.ensureDefaults()
            repository.checkAndResetIfNeeded()
            updateState.value = ServiceLocator.updateManager(getApplication()).checkForUpdates()
        }
    }

    fun onAppForeground() = viewModelScope.launch { repository.checkAndResetIfNeeded() }
    fun toggleTask(id: Long, completed: Boolean) = viewModelScope.launch { repository.toggleCompleted(id, completed) }
    fun addCustomTask(title: String, iconKey: String) = viewModelScope.launch { repository.addCustomTask(title, iconKey) }
    fun deleteCustomTask(id: Long) = viewModelScope.launch { repository.deleteCustomTask(id) }
    fun toggleEnabled(id: Long, enabled: Boolean) = viewModelScope.launch { repository.updateTaskEnabled(id, enabled) }
    fun resetAll() = viewModelScope.launch { repository.resetAllTasks() }
    fun setPinned(id: Long, pinned: Boolean) = viewModelScope.launch { repository.setPinned(id, pinned) }
    fun reorder(id: Long, newOrder: Int) = viewModelScope.launch { repository.reorder(id, newOrder) }
    fun rename(id: Long, title: String) = viewModelScope.launch { repository.updateTitle(id, title) }

    fun finishChecklist() = viewModelScope.launch {
        repository.markChecklistFinished()
        doneMessage.value = true
        ServiceLocator.reviewManager(getApplication()).requestReviewIfEligible(uiState.value.history.size)
    }

    fun consumeDoneMessage() { doneMessage.value = false }

    fun completeOnboarding(skip: Boolean = false) = viewModelScope.launch {
        prefs.setOnboardingDone(true)
    }

    fun setTheme(theme: AppTheme) = viewModelScope.launch { prefs.setTheme(theme) }

    fun setReminder(settings: ReminderSettings) = viewModelScope.launch {
        prefs.setReminder(settings)
        ReminderScheduler.scheduleReminder(getApplication(), settings)
    }
}
