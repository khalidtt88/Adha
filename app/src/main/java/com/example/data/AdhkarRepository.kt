package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class AdhkarRepository(
    private val dao: AdhkarDao,
    private val preferences: AdhkarPreferences,
    private val todayProvider: () -> String = {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
) {
    val displaySettings: Flow<DisplaySettings> = preferences.displaySettings

    fun observeAdhkar(period: AdhkarPeriod): Flow<List<AdhkarEntity>> =
        dao.observeByPeriod(period.name)

    suspend fun ensureInitializedForToday() {
        if (dao.getCount() == 0) {
            dao.insertAll(AdhkarSeedData.buildInitialAdhkar())
        }
        val today = todayProvider()
        val lastDate = preferences.getLastActiveDate()
        if (lastDate != today) {
            if (lastDate.isNotEmpty()) {
                dao.resetAll()
            }
            preferences.setLastActiveDate(today)
        }
    }

    suspend fun decrementCount(id: String) {
        dao.decrementCount(id)
    }

    suspend fun resetItem(id: String) {
        dao.resetItem(id)
    }

    suspend fun resetPeriod(period: AdhkarPeriod) {
        dao.resetPeriod(period.name)
    }

    suspend fun setShowTransliteration(enabled: Boolean) {
        preferences.setShowTransliteration(enabled)
    }

    suspend fun setShowTranslation(enabled: Boolean) {
        preferences.setShowTranslation(enabled)
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        preferences.setHapticFeedback(enabled)
    }
}
