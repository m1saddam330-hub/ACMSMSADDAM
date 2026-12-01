package app.motagri.data.local
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

class DatabaseKeyManager(private val context: Context) {
    private val alias = "motagri_db_key"
    fun getOrCreateKey(): ByteArray {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (!ks.containsAlias(alias)) {
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
                init(KeyGenParameterSpec.Builder(alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256).build())
                generateKey()
            }
        }
        val prefs = context.getSharedPreferences("db_key_prefs", Context.MODE_PRIVATE)
        val enc = prefs.getString("encrypted_key", null)
        if (enc != null) {
            val raw = Base64.decode(enc, Base64.NO_WRAP)
            val iv = raw.copyOfRange(0, 12); val ct = raw.copyOfRange(12, raw.size)
            return Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, ks.getKey(alias, null), GCMParameterSpec(128, iv))
            }.doFinal(ct)
        }
        val key = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, ks.getKey(alias, null))
        prefs.edit().putString("encrypted_key",
            Base64.encodeToString(c.iv + c.doFinal(key), Base64.NO_WRAP)).apply()
        return key
    }
}