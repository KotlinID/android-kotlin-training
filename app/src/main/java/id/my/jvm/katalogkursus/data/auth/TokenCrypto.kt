package id.my.jvm.katalogkursus.data.auth

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.10
 */

/** Enkripsi string ↔ teks Base64. Dipisah dari TokenStore agar bisa diganti versi palsu saat unit test. */
interface TokenCrypto {
    fun enkripsi(teks: String): String

    /** Melempar exception bila ciphertext rusak atau kunci sudah tidak ada. */
    fun dekripsi(sandi: String): String
}

/**
 * Sesi 5 (slide 88, 90): AES-256/GCM dengan kunci di **Android Keystore**. Kunci dibuat di dalam
 * Keystore (bisa di hardware/TEE) dan tidak pernah bisa dibaca aplikasi, hanya dipakai.
 *
 * Format hasil: Base64( IV 12 byte + ciphertext + tag GCM 16 byte ). IV acak baru di setiap enkripsi.
 */
@Singleton
class KeystoreTokenCrypto @Inject constructor() : TokenCrypto {

    private val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun kunci(): SecretKey =
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey ?: buatKunci()

    private fun buatKunci(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).run {
        init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        generateKey()
    }

    override fun enkripsi(teks: String): String {
        val cipher = Cipher.getInstance(TRANSFORMASI).apply { init(Cipher.ENCRYPT_MODE, kunci()) }
        val hasil = cipher.iv + cipher.doFinal(teks.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hasil, Base64.NO_WRAP)
    }

    override fun dekripsi(sandi: String): String {
        val data = Base64.decode(sandi, Base64.NO_WRAP)
        require(data.size > IV_BYTE) { "Ciphertext terlalu pendek" }
        val cipher = Cipher.getInstance(TRANSFORMASI).apply {
            init(Cipher.DECRYPT_MODE, kunci(), GCMParameterSpec(TAG_BIT, data, 0, IV_BYTE))
        }
        return String(cipher.doFinal(data, IV_BYTE, data.size - IV_BYTE), Charsets.UTF_8)
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "katalog_kursus_token"
        const val TRANSFORMASI = "AES/GCM/NoPadding"
        const val IV_BYTE = 12
        const val TAG_BIT = 128
    }
}
