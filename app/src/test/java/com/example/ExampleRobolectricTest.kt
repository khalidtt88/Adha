package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AdhkarDatabase
import com.example.data.AdhkarPeriod
import com.example.data.AdhkarPreferences
import com.example.data.AdhkarRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AdhkarDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AdhkarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `read app name from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Daily Adhkar", appName)
    }

    @Test
    fun `morning and evening adhkar include 33 and 100 counters and decrement to zero`() = runTest {
        val prefs = AdhkarPreferences(context)
        val repository = AdhkarRepository(database.adhkarDao(), prefs) { "2026-12-07" }
        repository.ensureInitializedForToday()

        val morning = repository.observeAdhkar(AdhkarPeriod.MORNING).first()
        val evening = repository.observeAdhkar(AdhkarPeriod.EVENING).first()

        assertTrue(morning.isNotEmpty())
        assertTrue(evening.isNotEmpty())

        val subhanallah33 = morning.first { it.targetCount == 33 }
        val praise100 = evening.first { it.targetCount == 100 }
        assertEquals(33, subhanallah33.remainingCount)
        assertEquals(100, praise100.remainingCount)

        // Tap 3 times on the 33-count Dhikr
        repeat(3) { repository.decrementCount(subhanallah33.id) }
        val after3 = repository.observeAdhkar(AdhkarPeriod.MORNING).first()
            .first { it.id == subhanallah33.id }
        assertEquals(30, after3.remainingCount)

        // Tap past targetCount to confirm it never drops below 0
        repeat(40) { repository.decrementCount(subhanallah33.id) }
        val completed = repository.observeAdhkar(AdhkarPeriod.MORNING).first()
            .first { it.id == subhanallah33.id }
        assertEquals(0, completed.remainingCount)
        assertTrue(completed.isCompleted)

        // Reset item back to 33
        repository.resetItem(subhanallah33.id)
        val reset = repository.observeAdhkar(AdhkarPeriod.MORNING).first()
            .first { it.id == subhanallah33.id }
        assertEquals(33, reset.remainingCount)
    }
}
