
package com.example.garage_tracker.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom

class AuthManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context,
        "garage_auth",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun register(email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase()

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return false
        }

        if (password.length < 8) return false
        if (preferences.contains("user_email")) return false

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val passwordHash = hashPassword(password, salt)

        preferences.edit()
            .putString("user_email", cleanEmail)
            .putString("password_hash", passwordHash)
            .putString("password_salt", salt.joinToString("") { "%02x".format(it) })
            .apply()

        return true
    }

    fun login(email: String, password: String): Boolean {
        val savedEmail = preferences.getString("user_email", null)
            ?: return false

        val savedHash = preferences.getString("password_hash", null)
            ?: return false

        val savedSalt = preferences.getString("password_salt", null)
            ?: return false

        if (email.trim().lowercase() != savedEmail) return false

        val salt = savedSalt.chunked(2)
            .map { it.toInt(16).toByte() }
            .toByteArray()

        val attemptedHash = hashPassword(password, salt)

        val matches = MessageDigest.isEqual(
            attemptedHash.toByteArray(),
            savedHash.toByteArray()
        )

        if (matches) {
            preferences.edit()
                .putBoolean("logged_in", true)
                .apply()
        }

        return matches
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("logged_in", false)
    }

    fun logout() {
        preferences.edit()
            .putBoolean("logged_in", false)
            .apply()
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
