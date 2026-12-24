package id.my.jvm.katalogkursus.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.jvm.katalogkursus.di.ApplicationScope
import id.my.jvm.katalogkursus.di.SesiStore
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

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

/**
 * Sesi 5 (slide 88–90): token login yang bertahan setelah aplikasi ditutup, tersimpan terenkripsi.
 *
 * - Nilai aktif tetap di memori ([token]) sehingga interceptor membaca tanpa I/O.
 * - Disk hanya berisi ciphertext ([TokenCrypto], kunci di Android Keystore) di DataStore `sesi`,
 *   terpisah dari pengaturan dan tidak ikut backup (lihat res/xml/data_extraction_rules.xml).
 * - Ciphertext rusak / kunci Keystore hilang (mis. data dipulihkan di HP lain) → dianggap logout.
 * - Token tidak pernah ditulis ke log.
 */
@Singleton
class EncryptedTokenStore @Inject constructor(
    @SesiStore private val dataStore: DataStore<Preferences>,
    private val crypto: TokenCrypto,
    @ApplicationScope scope: CoroutineScope,
) : TokenStore {

    // Satu kali baca saat pertama dipakai (file kecil): status login harus sudah pasti sebelum
    // start destination dipilih, jadi sengaja sinkron.
    private val _token = MutableStateFlow(runBlocking { muat() })
    override val token: StateFlow<Token?> = _token.asStateFlow()
    override val sudahLogin: Flow<Boolean> = _token.map { it != null }.distinctUntilChanged()

    /** Antrean tulis: simpan/hapus beruntun ditulis berurutan, yang terakhir selalu menang. */
    private val antrean = Channel<Token?>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (t in antrean) tulis(t)
        }
    }

    override fun accessToken(): String? = _token.value?.access
    override fun refreshToken(): String? = _token.value?.refresh

    override fun simpan(token: Token) {
        _token.value = token
        antrean.trySend(token)
    }

    override fun hapus() {
        _token.value = null
        antrean.trySend(null)
    }

    private suspend fun muat(): Token? {
        val pref = runCatching { dataStore.data.first() }.getOrNull() ?: return null
        val access = pref[KEY_ACCESS] ?: return null
        val refresh = pref[KEY_REFRESH] ?: return null
        return try {
            Token(crypto.dekripsi(access), crypto.dekripsi(refresh)).also {
                KatalogLog.info(TAG, "Sesi dipulihkan dari penyimpanan terenkripsi")
            }
        } catch (e: Exception) {
            KatalogLog.gagal(TAG, "Sesi tersimpan tidak bisa didekripsi, dianggap logout", e)
            runCatching { dataStore.edit { it.clear() } }
            null
        }
    }

    private suspend fun tulis(token: Token?) {
        try {
            dataStore.edit { pref ->
                if (token == null) {
                    pref.clear()
                } else {
                    pref[KEY_ACCESS] = crypto.enkripsi(token.access)
                    pref[KEY_REFRESH] = crypto.enkripsi(token.refresh)
                }
            }
        } catch (e: Exception) {
            // Gagal menulis tidak memutus sesi yang sedang berjalan; hanya tidak bertahan setelah restart.
            KatalogLog.gagal(TAG, "Gagal menyimpan sesi", e)
        }
    }

    private companion object {
        const val TAG = "Sesi"
        val KEY_ACCESS = stringPreferencesKey("access")
        val KEY_REFRESH = stringPreferencesKey("refresh")
    }
}
