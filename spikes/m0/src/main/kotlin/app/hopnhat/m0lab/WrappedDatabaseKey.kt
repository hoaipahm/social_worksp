package app.hopnhat.m0lab

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object WrappedDatabaseKey {
    @Synchronized fun load(context: Context): String {
        val preferences = context.getSharedPreferences("td-key", Context.MODE_PRIVATE)
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val alias = "hopnhat-m0-tdlib"
        val key = (store.getKey(alias, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(false).build())
        }.generateKey()
        val wrapped = preferences.getString("wrapped", null)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val bytes = if (wrapped != null) {
            val iv = Base64.decode(checkNotNull(preferences.getString("iv", null)), Base64.NO_WRAP)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.doFinal(Base64.decode(wrapped, Base64.NO_WRAP))
        } else {
            val generated = ByteArray(32).also { SecureRandom().nextBytes(it) }
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val encrypted = cipher.doFinal(generated)
            check(preferences.edit().putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .putString("wrapped", Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit())
            generated
        }
        return try { Base64.encodeToString(bytes, Base64.NO_WRAP) } finally { bytes.fill(0) }
    }
}
