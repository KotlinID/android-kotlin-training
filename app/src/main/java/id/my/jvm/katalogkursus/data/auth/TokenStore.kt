package id.my.jvm.katalogkursus.data.auth

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.17
 */

/** Pasangan token hasil login/refresh. */
data class Token(val access: String, val refresh: String)

/**
 * Tempat menyimpan sesi login (slide 53). Password pengguna TIDAK pernah disimpan.
 * Fungsi non-suspend karena dipanggil dari Interceptor/Authenticator yang berjalan di thread OkHttp.
 */
interface TokenStore {
    val token: StateFlow<Token?>
    val sudahLogin: Flow<Boolean>
    fun accessToken(): String?
    fun refreshToken(): String?
    fun simpan(token: Token)
    fun hapus()
}

/**
 * Sesi 3: token hanya di memori — hilang saat proses aplikasi mati, sehingga pengguna login ulang.
 * Sesi 5 menggantinya dengan penyimpanan terenkripsi (DataStore + Keystore) tanpa mengubah pemakainya.
 */
@Singleton
class InMemoryTokenStore @Inject constructor() : TokenStore {
    private val _token = MutableStateFlow<Token?>(null)
    override val token: StateFlow<Token?> = _token.asStateFlow()
    override val sudahLogin: Flow<Boolean> = _token.map { it != null }.distinctUntilChanged()

    override fun accessToken(): String? = _token.value?.access
    override fun refreshToken(): String? = _token.value?.refresh

    override fun simpan(token: Token) {
        _token.value = token
    }

    override fun hapus() {
        _token.value = null
    }
}
