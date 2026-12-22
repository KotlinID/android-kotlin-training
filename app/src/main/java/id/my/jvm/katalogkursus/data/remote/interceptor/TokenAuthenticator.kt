package id.my.jvm.katalogkursus.data.remote.interceptor

import android.util.Log
import id.my.jvm.katalogkursus.data.auth.SesiManager
import id.my.jvm.katalogkursus.data.auth.Token
import id.my.jvm.katalogkursus.data.auth.TokenStore
import id.my.jvm.katalogkursus.data.remote.api.RefreshApi
import id.my.jvm.katalogkursus.data.remote.dto.RefreshRequest
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.19
 */

/**
 * Dipanggil OkHttp otomatis saat respons 401 (slide 50 & 55):
 * minta access token baru dengan refresh token, lalu ulangi request yang gagal.
 *
 * - Mutex mencegah refresh ganda saat beberapa request paralel mendapat 401 bersamaan.
 * - Setelah mendapat kunci, cek dulu apakah request lain sudah memperbarui token.
 * - Bila refresh gagal: hapus sesi & beri tahu [SesiManager] → aplikasi kembali ke Login.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val refreshApi: Provider<RefreshApi>,
    private val sesiManager: SesiManager,
) : Authenticator {

    private val lock = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        val headerLama = response.request.header("Authorization")
            ?: return null // request tanpa token (mis. login salah password) → bukan urusan refresh
        if (response.jumlahPercobaan() >= 2) return null // sudah dicoba, menyerah

        return runBlocking {
            lock.withLock {
                val kini = tokenStore.accessToken()
                    ?: return@withLock null // sudah logout di tengah jalan
                if ("Bearer $kini" != headerLama) {
                    return@withLock response.request.denganToken(kini) // request lain sudah refresh
                }
                val refresh = tokenStore.refreshToken() ?: return@withLock null
                val baru = runCatching { refreshApi.get().refresh(RefreshRequest(refresh)) }
                    .onFailure { Log.w(TAG, "Refresh token gagal", it) }
                    .getOrNull()
                if (baru == null) {
                    tokenStore.hapus()
                    sesiManager.beritahuKedaluwarsa()
                    return@withLock null
                }
                tokenStore.simpan(Token(baru.accessToken, baru.refreshToken))
                response.request.denganToken(baru.accessToken)
            }
        }
    }

    private fun Request.denganToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()

    private fun Response.jumlahPercobaan(): Int {
        var n = 1
        var prior = priorResponse
        while (prior != null) {
            n++
            prior = prior.priorResponse
        }
        return n
    }

    private companion object {
        const val TAG = "TokenAuthenticator"
    }
}
