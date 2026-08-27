package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.engine.MasteryEngine
import com.example.domain.model.MasteryLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CodeQuest", appName)
    }

    @Test
    fun `mastery engine calculates levels accurately`() {
        val levelLearning = MasteryLevel.fromScore(30)
        val levelStrong = MasteryLevel.fromScore(75)
        val levelMastered = MasteryLevel.fromScore(95)

        assertEquals(MasteryLevel.LEARNING, levelLearning)
        assertEquals(MasteryLevel.STRONG, levelStrong)
        assertEquals(MasteryLevel.MASTERED, levelMastered)
    }
}
