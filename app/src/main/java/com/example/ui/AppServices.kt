package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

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
            return "Sanibonani! You are currently operating in Offline-First mode. You can practice all 28 interactive lessons and code studio exercises without data. When you reconnect, real-time Gemini AI assistance and mentor sync will resume."
        }
        return "Sanibonani! I am your KodeMamas AI tech guide. I can assist you with web programming (HTML, CSS, JavaScript), mobile development, and data automation. What would you like to build or solve today?"
    }
}
