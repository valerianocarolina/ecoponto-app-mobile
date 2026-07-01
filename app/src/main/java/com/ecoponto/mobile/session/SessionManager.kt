package com.ecoponto.mobile.session

import android.content.Context
import com.ecoponto.mobile.model.AuthSession
import com.ecoponto.mobile.model.AuthUser
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("ecoponto_session", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSession(): AuthSession? {
        val raw = prefs.getString(KEY_AUTH, null) ?: return null
        return parseSession(raw)
    }

    fun saveSession(token: String, user: AuthUser, tipo: String): AuthSession {
        val session = AuthSession(
            token = token,
            user = user,
            tipo = tipo,
            expiresAt = System.currentTimeMillis() + SESSION_DURATION_MS
        )
        prefs.edit().putString(KEY_AUTH, gson.toJson(session)).apply()
        return session
    }

    fun restoreSession(session: AuthSession): AuthSession {
        prefs.edit().putString(KEY_AUTH, gson.toJson(session)).apply()
        return session
    }

    fun clearSession() {
        prefs.edit().remove(KEY_AUTH).apply()
    }

    fun isBiometricEnabled(tipo: String): Boolean {
        return prefs.getBoolean(biometricEnabledKey(tipo), false) && getBiometricSession(tipo) != null
    }

    fun saveBiometricSession(session: AuthSession) {
        prefs.edit()
            .putBoolean(biometricEnabledKey(session.tipo), true)
            .putString(biometricSessionKey(session.tipo), gson.toJson(session))
            .apply()
    }

    fun clearBiometricSession(tipo: String) {
        prefs.edit()
            .remove(biometricEnabledKey(tipo))
            .remove(biometricSessionKey(tipo))
            .apply()
    }

    fun getBiometricSession(tipo: String): AuthSession? {
        val raw = prefs.getString(biometricSessionKey(tipo), null) ?: return null
        return parseSession(raw)
    }

    fun getFavoriteIds(userKey: String): Set<String> {
        val raw = prefs.getString(favoritesKey(userKey), null) ?: return emptySet()
        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type).toSet()
        }.getOrDefault(emptySet())
    }

    fun saveFavoriteIds(userKey: String, ids: Set<String>) {
        prefs.edit()
            .putString(favoritesKey(userKey), gson.toJson(ids.toList()))
            .apply()
    }

    private fun parseSession(raw: String): AuthSession? {
        return runCatching {
            gson.fromJson(raw, AuthSession::class.java)
        }.getOrNull()?.takeIf { it.expiresAt > System.currentTimeMillis() }
    }

    private fun favoritesKey(userKey: String): String {
        return "$KEY_FAVORITES_PREFIX:$userKey"
    }

    private fun biometricEnabledKey(tipo: String): String {
        return "$KEY_BIOMETRIC_ENABLED:$tipo"
    }

    private fun biometricSessionKey(tipo: String): String {
        return "$KEY_BIOMETRIC_SESSION:$tipo"
    }

    private companion object {
        const val KEY_AUTH = "auth"
        const val KEY_FAVORITES_PREFIX = "ecoponto:favorites"
        const val KEY_BIOMETRIC_ENABLED = "ecoponto:biometric:enabled"
        const val KEY_BIOMETRIC_SESSION = "ecoponto:biometric:session"
        const val SESSION_DURATION_MS = 1000L * 60L * 60L * 24L
    }
}
