package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Task
import com.example.data.TaskRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

sealed interface SyncStatus {
    object Idle : SyncStatus
    object Syncing : SyncStatus
    object Success : SyncStatus
    data class Error(val message: String) : SyncStatus
}

class TaskViewModel(
    application: Application,
    private val repository: TaskRepository
) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("todo_3d_prefs", Context.MODE_PRIVATE)

    // Sync Account ID state - load pre-stored value on launch
    private val _accountId = MutableStateFlow(sharedPrefs.getString("account_id", "") ?: "")
    val accountId: StateFlow<String> = _accountId.asStateFlow()

    // Active tasks observing the local Room DB directly
    val tasksState: StateFlow<List<Task>> = repository.activeTasksFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    init {
        // Automatically sync on open if there is an account ID stored
        val storedId = _accountId.value
        if (storedId.isNotBlank()) {
            triggerSync(storedId)
        }
    }

    fun setAccountId(id: String) {
        val cleanId = id.trim()
        _accountId.value = cleanId
        sharedPrefs.edit().putString("account_id", cleanId).apply()
        if (cleanId.isNotBlank()) {
            triggerSync(cleanId)
        }
    }

    fun triggerSync(id: String = _accountId.value) {
        if (id.isBlank()) {
            _syncStatus.value = SyncStatus.Error("Please enter an account ID")
            return
        }
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.Syncing
            val result = repository.syncWithCloud(id)
            result.onSuccess {
                _syncStatus.value = SyncStatus.Success
                // Let the success state persist for 2.5 seconds, then return to idle gently
                delay(2500)
                if (_syncStatus.value == SyncStatus.Success) {
                    _syncStatus.value = SyncStatus.Idle
                }
            }.onFailure { error ->
                _syncStatus.value = SyncStatus.Error(error.localizedMessage ?: "Sync connection failed")
            }
        }
    }

    fun resetSyncStatus() {
        _syncStatus.value = SyncStatus.Idle
    }

    fun addTask(title: String, description: String = "") {
        if (title.isBlank()) return
        viewModelScope.launch {
            val task = Task(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                description = description.trim(),
                isCompleted = false,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isDeleted = false
            )
            repository.insertTask(task)
            
            // Auto-sync after adding if account is configured
            if (_accountId.value.isNotBlank()) {
                triggerSync()
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(
                isCompleted = !task.isCompleted,
                updatedAt = System.currentTimeMillis()
            )
            repository.insertTask(updated)
            
            // Auto-sync after status changes
            if (_accountId.value.isNotBlank()) {
                triggerSync()
            }
        }
    }

    fun removeTask(task: Task) {
        viewModelScope.launch {
            repository.softDeleteTask(task)
            
            // Auto-sync deletions immediately
            if (_accountId.value.isNotBlank()) {
                triggerSync()
            }
        }
    }
}

class TaskViewModelFactory(
    private val application: Application,
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
