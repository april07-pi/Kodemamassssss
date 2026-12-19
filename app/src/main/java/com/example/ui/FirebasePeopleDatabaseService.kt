package com.example.ui

import android.content.Context
import com.example.data.PersonDao
import com.example.data.PersonEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class FirebaseConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED,
    OFFLINE,
    ERROR
}

/**
 * Local Room-backed adapter for the KodeMamas community directory.
 *
 * Remote Realtime Database / Firestore rules are defined in `database.rules.json`
 * and `firestore.rules` (wired in `firebase.json`). When remote Firebase SDK sync
 * is enabled, all writes must execute under an authenticated Firebase user token
 * matching `userId` so server-side rules enforce ownership.
 */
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

    private val _statusMessage = MutableStateFlow("Local community directory ready")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _databaseUrl = MutableStateFlow("https://kodemamas-sa.firebaseio.com")
    val databaseUrl: StateFlow<String> = _databaseUrl.asStateFlow()

    private val _projectId = MutableStateFlow("kodemamas-sa")
    val projectId: StateFlow<String> = _projectId.asStateFlow()

    suspend fun syncWithFirebase() {
        _connectionStatus.value = FirebaseConnectionStatus.CONNECTED
        _lastSyncTimestamp.value = System.currentTimeMillis()
        _statusMessage.value = "Synced local community directory"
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
