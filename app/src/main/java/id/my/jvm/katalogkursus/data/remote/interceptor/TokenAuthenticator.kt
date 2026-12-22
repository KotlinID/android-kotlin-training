package id.my.jvm.katalogkursus.data.remote.interceptor

import id.my.jvm.katalogkursus.data.auth.SesiManager
import id.my.jvm.katalogkursus.data.auth.Token
import id.my.jvm.katalogkursus.data.auth.TokenStore
import id.my.jvm.katalogkursus.data.remote.api.RefreshApi
import id.my.jvm.katalogkursus.data.remote.dto.RefreshRequest
import id.my.jvm.katalogkursus.util.KatalogLog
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
                KatalogLog.mulai(TAG, "Access token kedaluwarsa (401), tukar refresh token")
                val baru = runCatching { refreshApi.get().refresh(RefreshRequest(refresh)) }
                    .onFailure { KatalogLog.gagal(TAG, "Refresh token gagal, sesi berakhir", it) }
                    .getOrNull()
                if (baru == null) {
                    tokenStore.hapus()
                    sesiManager.beritahuKedaluwarsa()
                    return@withLock null
                }
                tokenStore.simpan(Token(baru.accessToken, baru.refreshToken))
                KatalogLog.berhasil(TAG, "Token diperbarui, request diulang: ${response.request.url.encodedPath}")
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
        const val TAG = "Auth"
    }
}
