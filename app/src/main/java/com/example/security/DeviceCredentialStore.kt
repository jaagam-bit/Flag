package com.example.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts and stores the owner's exact entered username and password locally on this device
 * using an Android Keystore AES-GCM key, along with the 24-hour credential check timestamp.
 */
class DeviceCredentialStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    data class SavedCredentials(
        val username: String,
        val password: String,
    )

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        return "$ivB64:$dataB64"
    }

    private fun decrypt(payload: String): String? {
        return runCatching {
            val parts = payload.split(":", limit = 2)
            if (parts.size != 2) return null
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrNull()
    }

    fun saveCredentials(username: String, password: String, loginTimestamp: Long) {
        val encUser = runCatching { encrypt(username) }.getOrNull() ?: return
        val encPass = runCatching { encrypt(password) }.getOrNull() ?: return
        prefs.edit()
            .putString(KEY_ENC_USERNAME, encUser)
            .putString(KEY_ENC_PASSWORD, encPass)
            .putLong(KEY_LAST_CRED_LOGIN_AT, loginTimestamp)
            .apply()
    }

    fun getSavedCredentials(): SavedCredentials? {
        val encUser = prefs.getString(KEY_ENC_USERNAME, null) ?: return null
        val encPass = prefs.getString(KEY_ENC_PASSWORD, null) ?: return null
        val user = decrypt(encUser) ?: return null
        val pass = decrypt(encPass) ?: return null
        return SavedCredentials(username = user, password = pass)
    }

    fun hasSavedCredentials(): Boolean {
        return !prefs.getString(KEY_ENC_USERNAME, null).isNullOrEmpty() &&
            !prefs.getString(KEY_ENC_PASSWORD, null).isNullOrEmpty()
    }

    fun getLastCredentialLoginAt(): Long? {
        val ts = prefs.getLong(KEY_LAST_CRED_LOGIN_AT, 0L)
        return ts.takeIf { it > 0L }
    }

    fun isSessionValid24h(nowMs: Long = System.currentTimeMillis()): Boolean {
        val last = getLastCredentialLoginAt() ?: return false
        return hasSavedCredentials() && (nowMs - last) < TWENTY_FOUR_HOURS_MS
    }

    fun clearSessionTimestamp() {
        prefs.edit().remove(KEY_LAST_CRED_LOGIN_AT).apply()
    }

    fun clearAll() {
        prefs.edit()
            .remove(KEY_ENC_USERNAME)
            .remove(KEY_ENC_PASSWORD)
            .remove(KEY_LAST_CRED_LOGIN_AT)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "parshav_owner_secure_prefs"
        private const val KEY_ENC_USERNAME = "enc_owner_username"
        private const val KEY_ENC_PASSWORD = "enc_owner_password"
        private const val KEY_LAST_CRED_LOGIN_AT = "owner_last_cred_login_at"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "parshav_owner_cred_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        const val TWENTY_FOUR_HOURS_MS = 24L * 60L * 60L * 1000L
    }
}
