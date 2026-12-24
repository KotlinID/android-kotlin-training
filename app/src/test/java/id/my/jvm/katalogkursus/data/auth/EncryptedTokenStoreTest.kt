package id.my.jvm.katalogkursus.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.14
 */
class EncryptedTokenStoreTest {

    /** Robolectric/JVM tidak punya AndroidKeyStore: enkripsi palsu yang bisa dikenali dan bisa gagal. */
    private class CryptoPalsu : TokenCrypto {
        var kunciHilang = false
        override fun enkripsi(teks: String) = "ENC(" + teks.reversed() + ")"
        override fun dekripsi(sandi: String): String {
            check(!kunciHilang) { "Kunci Keystore tidak ada" }
            require(sandi.startsWith("ENC(") && sandi.endsWith(")")) { "Ciphertext rusak" }
            return sandi.removePrefix("ENC(").removeSuffix(")").reversed()
        }
    }

    private lateinit var folder: File
    private lateinit var scope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private val crypto = CryptoPalsu()

    @Before
    fun setUp() {
        folder = Files.createTempDirectory("sesi").toFile()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        dataStore = PreferenceDataStoreFactory.create(scope = scope) { File(folder, "sesi.preferences_pb") }
    }

    @After
    fun tearDown() {
        scope.cancel()
        folder.deleteRecursively()
    }

    private fun store() = EncryptedTokenStore(dataStore, crypto, scope)

    /** Penulisan berjalan di antrean latar: tunggu sampai isi DataStore sesuai. */
    private fun tungguDisk(cocok: (Preferences) -> Boolean) = runBlocking {
        withTimeout(5_000) { while (!cocok(dataStore.data.first())) delay(10) }
    }

    @Test
    fun `token tersimpan terenkripsi dan pulih di instance baru`() {
        val pertama = store()
        assertNull(pertama.accessToken())
        pertama.simpan(Token("akses-1", "refresh-1"))
        assertEquals("akses-1", pertama.accessToken()) // langsung dari memori
        tungguDisk { it.asMap().isNotEmpty() }

        val isiDisk = runBlocking { dataStore.data.first() }.asMap().values.map { it.toString() }
        assertTrue(isiDisk.all { it.startsWith("ENC(") })
        assertFalse(isiDisk.any { "akses-1" in it || "refresh-1" in it })

        val kedua = store() // seperti aplikasi dibuka lagi
        assertEquals(Token("akses-1", "refresh-1"), kedua.token.value)
        assertTrue(runBlocking { kedua.sudahLogin.first() })
    }

    @Test
    fun `simpan beruntun yang terakhir menang`() {
        val s = store()
        repeat(20) { s.simpan(Token("akses-$it", "refresh-$it")) }
        tungguDisk { it[stringPreferencesKey("access")] == crypto.enkripsi("akses-19") }
        assertEquals("akses-19", store().accessToken())
    }

    @Test
    fun `hapus mengosongkan disk`() {
        val s = store()
        s.simpan(Token("a", "r"))
        tungguDisk { it.asMap().isNotEmpty() }
        s.hapus()
        assertNull(s.accessToken())
        tungguDisk { it.asMap().isEmpty() }
        assertNull(store().token.value)
    }

    @Test
    fun `ciphertext rusak dianggap logout dan dibersihkan`() {
        runBlocking {
            dataStore.edit {
                it[stringPreferencesKey("access")] = "bukan-sandi"
                it[stringPreferencesKey("refresh")] = "bukan-sandi"
            }
        }
        assertNull(store().token.value)
        tungguDisk { it.asMap().isEmpty() }
    }

    @Test
    fun `kunci Keystore hilang dianggap logout`() {
        store().simpan(Token("a", "r"))
        tungguDisk { it.asMap().isNotEmpty() }
        crypto.kunciHilang = true
        assertNull(store().accessToken())
    }
}
