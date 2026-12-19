package com.example

import android.app.Application
import android.content.Context
import android.util.Base64
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.ui.MainViewModel
import com.example.ui.SecurityUtils
import com.example.ui.theme.Localization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SecurityAndMigrationTest {

    private lateinit var app: Application
    private lateinit var prefs: android.content.SharedPreferences

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        prefs = app.getSharedPreferences("kodemamas_ai_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
    }

    @Test
    fun `pbkdf2 hashing uses 600k iterations and unique salts`() {
        val first = SecurityUtils.hashPassword("KodeMamas#2026")
        val second = SecurityUtils.hashPassword("KodeMamas#2026")

        assertEquals(SecurityUtils.ALGORITHM_PBKDF2_SHA256, first.algorithm)
        assertEquals(600_000, first.iterations)
        assertNotEquals(first.saltBase64, second.saltBase64)
        assertNotEquals(first.hashBase64, second.hashBase64)

        assertTrue(
            SecurityUtils.verifyPassword(
                candidate = "KodeMamas#2026",
                storedHash = first.hashBase64,
                storedSalt = first.saltBase64,
                iterations = first.iterations,
                algorithm = first.algorithm
            )
        )
        assertFalse(
            SecurityUtils.verifyPassword(
                candidate = "WrongPassword",
                storedHash = first.hashBase64,
                storedSalt = first.saltBase64,
                iterations = first.iterations,
                algorithm = first.algorithm
            )
        )
        assertFalse(SecurityUtils.needsRehash(first.iterations, first.algorithm))
    }

    @Test
    fun `legacy sha256 password verifies and flags rehash`() {
        val salt = ByteArray(16) { it.toByte() }
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest("LegacyPass99".toByteArray(Charsets.UTF_8))

        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(digest, Base64.NO_WRAP)

        assertTrue(
            SecurityUtils.verifyPassword(
                candidate = "LegacyPass99",
                storedHash = hashB64,
                storedSalt = saltB64,
                iterations = 0,
                algorithm = SecurityUtils.ALGORITHM_LEGACY_SHA256
            )
        )
        assertTrue(SecurityUtils.needsRehash(0, SecurityUtils.ALGORITHM_LEGACY_SHA256))
        assertTrue(SecurityUtils.needsRehash(10_000, SecurityUtils.ALGORITHM_PBKDF2_SHA256))
    }

    @Test
    fun `payment reference validation rejects unsafe inputs`() {
        assertTrue(SecurityUtils.isValidPaymentReference("CAPITEC_2026-01"))
        assertFalse(SecurityUtils.isValidPaymentReference("ab"))
        assertFalse(SecurityUtils.isValidPaymentReference("bad ref with spaces!"))
        assertEquals("Hello World", SecurityUtils.sanitizePlainText("  Hello\nWorld\t ", 50))
    }

    @Test
    fun `logout persists logged out state and login upgrades legacy hash`() {
        val salt = ByteArray(16) { (it + 3).toByte() }
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val legacyDigest = md.digest("ThandiPass123".toByteArray(Charsets.UTF_8))

        prefs.edit()
            .putString("auth_pwd_hash", Base64.encodeToString(legacyDigest, Base64.NO_WRAP))
            .putString("auth_pwd_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putBoolean("user_authenticated", true)
            .commit()

        val viewModel = MainViewModel(app)
        assertTrue(viewModel.isAuthenticated.value)

        viewModel.logout()
        assertFalse(viewModel.isAuthenticated.value)
        assertFalse(prefs.getBoolean("user_authenticated", true))

        // Re-creating a ViewModel must keep the logged-out state persisted.
        val restartedVm = MainViewModel(app)
        assertFalse(restartedVm.isAuthenticated.value)

        assertFalse(restartedVm.verifyAndLogin("IncorrectPass"))
        assertFalse(restartedVm.isAuthenticated.value)

        assertTrue(restartedVm.verifyAndLogin("ThandiPass123"))
        assertTrue(restartedVm.isAuthenticated.value)
        assertTrue(prefs.getBoolean("user_authenticated", false))
        assertEquals(
            SecurityUtils.ALGORITHM_PBKDF2_SHA256,
            prefs.getString("auth_pwd_algorithm", null)
        )
        assertEquals(
            SecurityUtils.DEFAULT_PBKDF2_ITERATIONS,
            prefs.getInt("auth_pwd_iterations", 0)
        )
    }

    @Test
    fun `payment reference stays pending verification without server approval`() {
        val viewModel = MainViewModel(app)
        val accepted = viewModel.submitPaymentReference("PREMIUM", "EFT_987654")
        assertTrue(accepted)
        assertEquals("PENDING_VERIFICATION", viewModel.paymentStatus.value)

        viewModel.verifyPaymentByAdmin()
        assertEquals("PENDING_VERIFICATION", viewModel.paymentStatus.value)

        viewModel.claimPremiumUpgrade()
        assertEquals("PENDING_VERIFICATION", viewModel.paymentStatus.value)
    }

    @Test
    fun `room migration 1 to 2 preserves learner profile and progress`() {
        val dbName = "migration_test_${System.nanoTime()}.db"
        val factory = FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(app)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE `user_profiles` (
                                `id` INTEGER NOT NULL,
                                `name` TEXT NOT NULL,
                                `email` TEXT NOT NULL,
                                `role` TEXT NOT NULL,
                                `xp` INTEGER NOT NULL,
                                `streak` INTEGER NOT NULL,
                                `isPremium` INTEGER NOT NULL,
                                `completedLessonsCount` INTEGER NOT NULL,
                                `currentCourseTitle` TEXT NOT NULL,
                                `dataSavingMode` INTEGER NOT NULL,
                                `hasDownloadedOffline` INTEGER NOT NULL,
                                PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE `user_progress` (
                                `id` TEXT NOT NULL,
                                `lessonId` TEXT NOT NULL,
                                `isCompleted` INTEGER NOT NULL,
                                `score` INTEGER NOT NULL,
                                `completedAtTimestamp` INTEGER NOT NULL,
                                `lastCodeSaved` TEXT NOT NULL,
                                PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            INSERT INTO `user_profiles` VALUES (
                                1, 'Nokwazi Nobuhle Xaba', 'xabanokwazi008@gmail.com',
                                'Mama', 450, 7, 1, 5, 'Web Dev Starter', 0, 1
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            INSERT INTO `user_progress` VALUES (
                                'prog_1', 'lesson_html_1', 1, 95, 1700000000000, '<h1>Sawubona</h1>'
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val db = helper.writableDatabase
        AppDatabase.MIGRATION_1_2.migrate(db)

        db.query("SELECT `name`, `xp`, `languageCode` FROM `user_profiles` WHERE `id` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Nokwazi Nobuhle Xaba", c.getString(0))
            assertEquals(450, c.getInt(1))
            assertEquals("en", c.getString(2))
        }

        db.query("SELECT `lessonId`, `isCompleted`, `score`, `currentStepIndex`, `quizCompleted` FROM `user_progress` WHERE `id` = 'prog_1'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("lesson_html_1", c.getString(0))
            assertEquals(1, c.getInt(1))
            assertEquals(95, c.getInt(2))
            assertEquals(0, c.getInt(3))
            assertEquals(0, c.getInt(4))
        }

        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='people'").use { c ->
            assertTrue(c.moveToFirst())
        }

        helper.close()
        app.deleteDatabase(dbName)
    }

    @Test
    fun `milestone headline localizes learner concept and language`() {
        val enHeadline = Localization.getMilestoneHeadline("Thandi", "Loops", "isiZulu", "en")
        assertTrue(enHeadline.contains("Thandi"))
        assertTrue(enHeadline.contains("Loops"))
        assertTrue(enHeadline.contains("isiZulu"))

        val zuHeadline = Localization.getMilestoneHeadline("Thandi", "Loops", "isiZulu", "zu")
        assertTrue(zuHeadline.contains("Thandi"))
        assertTrue(zuHeadline.contains("Loops"))
        assertTrue(zuHeadline.contains("isiZulu"))
    }
}
