package com.example

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ProductiveLessonsData
import com.example.ui.GeminiService
import com.example.ui.MultilingualAiEngine
import com.example.ui.theme.CurriculumLocalization
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultilingualAiAndLessonsTest {

    @Test
    fun `ai responds distinctly in all 12 official south african languages`() {
        val codes = MultilingualAiEngine.supportedLanguageCodes
        assertEquals(12, codes.size)

        val responses = codes.associateWith { code ->
            MultilingualAiEngine.generateResponse("How do I make a budget in Python?", code, isOnline = true)
        }

        // Every language returns a non-blank localized response distinct from English (for non-en codes)
        val english = responses.getValue("en")
        codes.forEach { code ->
            val reply = responses.getValue(code)
            assertTrue("Empty reply for $code", reply.isNotBlank())
            if (code != "en") {
                assertNotEquals("Expected localized reply for $code", english, reply)
            }
        }

        // Spot-check authentic language markers
        assertTrue(responses.getValue("zu").contains("Yebo Mama"))
        assertTrue(responses.getValue("xh").contains("Ewe Mama"))
        assertTrue(responses.getValue("af").contains("begrotings"))
        assertTrue(responses.getValue("ts").contains("Avuxeni"))
        assertTrue(responses.getValue("ve").contains("Vho-Mama"))
        assertTrue(responses.getValue("nr").contains("Lotjhani"))
        assertTrue(responses.getValue("sasl").contains("SASL"))
    }

    @Test
    fun `ai auto detects south african language and appends localized offline notice`() = runBlocking {
        assertEquals("zu", MultilingualAiEngine.detectSouthAfricanLanguage("Sawubona, ngifuna ukufunda Python"))
        assertEquals("xh", MultilingualAiEngine.detectSouthAfricanLanguage("Molo, ndifuna uncedo nge-HTML"))
        assertEquals("af", MultilingualAiEngine.detectSouthAfricanLanguage("Goeie dag, help met my begroting"))
        assertEquals("ts", MultilingualAiEngine.detectSouthAfricanLanguage("Avuxeni, ndzi lava ku dyondza CSS"))

        val offlineZulu = GeminiService.generateResponse(
            prompt = "Sawubona, ngifuna usizo nge-HTML",
            systemInstruction = "",
            enableGoogleSearch = false,
            isOnline = false,
            languageCode = "auto"
        )
        assertTrue(offlineZulu.contains("Yebo Mama"))
        assertTrue(offlineZulu.contains("36"))
    }

    @Test
    fun `productive lessons seed cleanly with 24 steps 16 quizzes and 12 language translations`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            ProductiveLessonsData.seedProductiveLessonsIfNeeded(db)

            val seededLessons = db.lessonDao().getAllLessons().first()
            assertEquals(8, seededLessons.size)
            assertEquals(24, db.lessonStepDao().getStepCount())
            assertEquals(16, db.quizDao().getQuizCount())

            // Re-running seeding must be idempotent
            ProductiveLessonsData.seedProductiveLessonsIfNeeded(db)
            assertEquals(8, db.lessonDao().getLessonCount())
            assertEquals(24, db.lessonStepDao().getStepCount())
            assertEquals(16, db.quizDao().getQuizCount())

            // Every step has translated titles for non-English SA languages
            val nonEnglish = MultilingualAiEngine.supportedLanguageCodes.filter { it != "en" }
            ProductiveLessonsData.steps.forEach { step ->
                nonEnglish.forEach { lang ->
                    val localizedTitle = CurriculumLocalization.getStepTitle(step.id, lang, step.title)
                    assertFalse("Missing translation for ${step.id} ($lang)", localizedTitle.isBlank())
                    assertNotEquals(
                        "Untranslated title for ${step.id} ($lang)",
                        step.title,
                        localizedTitle
                    )
                }
            }
        } finally {
            db.close()
        }
    }
}
