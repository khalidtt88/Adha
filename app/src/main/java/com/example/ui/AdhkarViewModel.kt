package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdhkarEntity
import com.example.data.AdhkarPeriod
import com.example.data.AdhkarRepository
import com.example.data.DisplaySettings
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdhkarUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: AdhkarPeriod = defaultPeriodForHour(),
    val morningItems: List<AdhkarEntity> = emptyList(),
    val eveningItems: List<AdhkarEntity> = emptyList(),
    val focusedAdhkarId: String? = null,
    val displaySettings: DisplaySettings = DisplaySettings()
) {
    val activeItems: List<AdhkarEntity>
        get() = if (selectedPeriod == AdhkarPeriod.MORNING) morningItems else eveningItems

    val completedItemsCount: Int
        get() = activeItems.count { it.isCompleted }

    val totalItemsCount: Int
        get() = activeItems.size

    val sessionProgressFraction: Float
        get() {
            val totalTaps = activeItems.sumOf { it.targetCount }
            if (totalTaps == 0) return 0f
            val completedTaps = activeItems.sumOf { it.completedCount }
            return completedTaps.toFloat() / totalTaps.toFloat()
        }

    val hasAnyProgressInActivePeriod: Boolean
        get() = activeItems.any { it.remainingCount < it.targetCount }

    val focusedItem: AdhkarEntity?
        get() = focusedAdhkarId?.let { id ->
            activeItems.firstOrNull { it.id == id }
                ?: morningItems.firstOrNull { it.id == id }
                ?: eveningItems.firstOrNull { it.id == id }
        }
}

private fun defaultPeriodForHour(): AdhkarPeriod {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return if (hour in 4..14) AdhkarPeriod.MORNING else AdhkarPeriod.EVENING
}

class AdhkarViewModel(
    private val repository: AdhkarRepository
) : ViewModel() {

    private val isInitialized = MutableStateFlow(false)
    private val selectedPeriod = MutableStateFlow(defaultPeriodForHour())
    private val focusedAdhkarId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AdhkarUiState> = combine(
        isInitialized,
        selectedPeriod,
        repository.observeAdhkar(AdhkarPeriod.MORNING),
        repository.observeAdhkar(AdhkarPeriod.EVENING),
        combine(focusedAdhkarId, repository.displaySettings) { focusedId, settings ->
            focusedId to settings
        }
    ) { initialized, period, morning, evening, (focusedId, settings) ->
        AdhkarUiState(
            isLoading = !initialized && morning.isEmpty() && evening.isEmpty(),
            selectedPeriod = period,
            morningItems = morning,
            eveningItems = evening,
            focusedAdhkarId = focusedId,
            displaySettings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdhkarUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitializedForToday()
            isInitialized.value = true
        }
    }

    fun selectPeriod(period: AdhkarPeriod) {
        selectedPeriod.value = period
        val currentFocused = focusedAdhkarId.value ?: return
        val newList = if (period == AdhkarPeriod.MORNING) {
            uiState.value.morningItems
        } else {
            uiState.value.eveningItems
        }
        if (newList.none { it.id == currentFocused }) {
            focusedAdhkarId.value = null
        }
    }

    fun decrementCounter(id: String) {
        viewModelScope.launch {
            repository.decrementCount(id)
        }
    }

    fun resetItem(id: String) {
        viewModelScope.launch {
            repository.resetItem(id)
        }
    }

    fun resetSelectedPeriod() {
        val period = selectedPeriod.value
        viewModelScope.launch {
            repository.resetPeriod(period)
        }
    }

    fun openFocusMode(id: String) {
        focusedAdhkarId.value = id
    }

    fun closeFocusMode() {
        focusedAdhkarId.value = null
    }

    fun navigateFocus(offset: Int) {
        val items = uiState.value.activeItems
        val currentId = focusedAdhkarId.value ?: return
        val currentIndex = items.indexOfFirst { it.id == currentId }
        if (currentIndex == -1) return
        val nextIndex = (currentIndex + offset).coerceIn(0, items.lastIndex)
        focusedAdhkarId.value = items[nextIndex].id
    }

    fun setShowTransliteration(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowTransliteration(enabled)
        }
    }

    fun setShowTranslation(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowTranslation(enabled)
        }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticFeedback(enabled)
        }
    }

    class Factory(private val repository: AdhkarRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdhkarViewModel::class.java)) {
                return AdhkarViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
