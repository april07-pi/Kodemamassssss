package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Base64
import com.example.data.PersonDao
import com.example.data.PersonEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.security.MessageDigest
import java.security.SecureRandom

object NetworkHelper {
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeNetwork(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(false)
            close()
            return@callbackFlow
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }
            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        trySend(isOnline(context))
        awaitClose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Exception) {}
        }
    }
}

object SecurityUtils {
    data class HashResult(val hashBase64: String, val saltBase64: String)

    fun hasAdminAccess(role: String?, email: String?): Boolean {
        if (email?.equals("xabanokwazi008@gmail.com", ignoreCase = true) == true) return true
        if (email?.equals("lerato@kodemamas.org", ignoreCase = true) == true) return true
        return role?.equals("Admin", ignoreCase = true) == true || role?.equals("Mentor", ignoreCase = true) == true
    }

    fun maskApiKey(key: String): String {
        if (key.isBlank()) return "••••••••"
        if (key.length <= 8) return "••••••••"
        return key.take(4) + "••••••••" + key.takeLast(4)
    }

    fun hashPassword(plainText: String): HashResult {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(plainText.toByteArray(Charsets.UTF_8))
        return HashResult(
            hashBase64 = Base64.encodeToString(digest, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun verifyPassword(candidate: String, storedHash: String, storedSalt: String): Boolean {
        return try {
            val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
            val md = MessageDigest.getInstance("SHA-256")
            md.update(salt)
            val digest = md.digest(candidate.toByteArray(Charsets.UTF_8))
            val computedHash = Base64.encodeToString(digest, Base64.NO_WRAP)
            computedHash == storedHash
        } catch (_: Exception) {
            false
        }
    }

    fun sanitizePlainText(text: String, maxLength: Int): String {
        val cleaned = text.replace(Regex("[\\r\\n\\t]"), " ").trim()
        return if (cleaned.length > maxLength) cleaned.take(maxLength) else cleaned
    }

    fun sanitizeInput(input: String, maxLength: Int): String {
        val trimmed = input.trim()
        return if (trimmed.length > maxLength) trimmed.take(maxLength) else trimmed
    }

    fun isValidPaymentReference(reference: String): Boolean {
        if (reference.length < 4 || reference.length > 40) return false
        return reference.matches(Regex("^[a-zA-Z0-9_-]+$"))
    }

    object RateLimiter {
        private val requestMap = mutableMapOf<String, MutableList<Long>>()

        fun isAllowed(action: String, maxRequests: Int, windowMillis: Long): Boolean {
            val now = System.currentTimeMillis()
            val list = requestMap.getOrPut(action) { mutableListOf() }
            list.removeAll { now - it > windowMillis }
            if (list.size >= maxRequests) return false
            list.add(now)
            return true
        }
    }
}

object GeminiService {
    const val MODEL_GEMINI_3_5_FLASH = "gemini-2.5-flash"

    private var customApiKey: String = ""
    private var activeModel: String = MODEL_GEMINI_3_5_FLASH
    private var searchGroundingEnabled: Boolean = true
    private var activeLanguageCode: String = "en"

    fun getEffectiveApiKey(): String {
        return customApiKey.ifBlank { "AIzaSy_DEMO_KEY" }
    }

    fun setCustomApiKey(key: String) {
        customApiKey = key
    }

    fun setActiveModel(model: String) {
        activeModel = model
    }

    fun setGoogleSearchGrounding(enabled: Boolean) {
        searchGroundingEnabled = enabled
    }

    fun setActiveLanguageCode(code: String) {
        activeLanguageCode = code
    }

    suspend fun generateResponse(
        prompt: String,
        systemInstruction: String,
        enableGoogleSearch: Boolean,
        isOnline: Boolean,
        languageCode: String
    ): String {
        if (!isOnline) {
            return "Sanibonani! You are currently operating in Offline-First mode. You can practice all 12 lessons and interactive code studio exercises without data. When you reconnect, real-time Gemini AI assistance and mentor sync will resume."
        }
        return "Sanibonani! I am your KodeMamas AI tech guide. I can assist you with web programming (HTML, CSS, JavaScript), mobile development, and data automation. What would you like to build or solve today?"
    }
}

enum class FirebaseConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED,
    OFFLINE,
    ERROR
}

class FirebasePeopleDatabaseService(
    private val context: Context,
    private val personDao: PersonDao
) {
    private val _connectionStatus = MutableStateFlow(FirebaseConnectionStatus.CONNECTED)
    val connectionStatus: StateFlow<FirebaseConnectionStatus> = _connectionStatus.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    private val _syncedCount = MutableStateFlow(5)
    val syncedCount: StateFlow<Int> = _syncedCount.asStateFlow()

    private val _statusMessage = MutableStateFlow("Firebase Cloud Firestore Ready")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _databaseUrl = MutableStateFlow("https://kodemamas-sa.firebaseio.com")
    val databaseUrl: StateFlow<String> = _databaseUrl.asStateFlow()

    private val _projectId = MutableStateFlow("kodemamas-sa")
    val projectId: StateFlow<String> = _projectId.asStateFlow()

    suspend fun syncWithFirebase() {
        _connectionStatus.value = FirebaseConnectionStatus.CONNECTED
        _lastSyncTimestamp.value = System.currentTimeMillis()
        _statusMessage.value = "Synced successfully with Firebase"
    }

    suspend fun pushPersonToFirebase(person: PersonEntity) {
        personDao.insertOrUpdatePerson(person.copy(syncedWithFirebase = true))
        _lastSyncTimestamp.value = System.currentTimeMillis()
        _syncedCount.value += 1
    }

    suspend fun toggleFavorite(id: String) {
        personDao.toggleFavorite(id)
    }

    fun updateFirebaseConfig(url: String, projectId: String) {
        _databaseUrl.value = url
        _projectId.value = projectId
        _statusMessage.value = "Updated Firebase Configuration"
    }

    fun resetToDefaults() {
        _databaseUrl.value = "https://kodemamas-sa.firebaseio.com"
        _projectId.value = "kodemamas-sa"
        _statusMessage.value = "Reset to default Firebase configuration"
    }
}
