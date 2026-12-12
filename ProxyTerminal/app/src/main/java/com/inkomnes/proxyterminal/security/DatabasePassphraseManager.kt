package com.inkomnes.proxyterminal.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom

object DatabasePassphraseManager {

    private const val PREF_NAME = "proxy_terminal_secure_prefs"
    private const val KEY_DB_PASSPHRASE = "db_aes256_passphrase"
    private const val KEY_PIN_SALT = "user_pin_salt"

    private fun getEncryptedPrefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREF_NAME,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    /**
     * Mengambil atau membuat passphrase 32-byte untuk enkripsi database SQLCipher (AES-256).
     */
    fun getDatabasePassphrase(context: Context): ByteArray {
        val prefs = getEncryptedPrefs(context)
        val existingBase64 = prefs.getString(KEY_DB_PASSPHRASE, null)

        if (existingBase64 != null) {
            return Base64.decode(existingBase64, Base64.NO_WRAP)
        }

        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val encoded = Base64.encodeToString(randomBytes, Base64.NO_WRAP)

        prefs.edit().putString(KEY_DB_PASSPHRASE, encoded).apply()
        return randomBytes
    }

    /**
     * Membuat hash SHA-256 + Salt untuk PIN 6-digit pengguna agar PIN asli tidak pernah tersimpan.
     */
    fun hashPin(context: Context, rawPin: String): String {
        val prefs = getEncryptedPrefs(context)
        var salt = prefs.getString(KEY_PIN_SALT, null)
        if (salt == null) {
            val saltBytes = ByteArray(16)
            SecureRandom().nextBytes(saltBytes)
            salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
            prefs.edit().putString(KEY_PIN_SALT, salt).apply()
        }

        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest("$salt:$rawPin".toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashBytes, Base64.NO_WRAP)
    }
}