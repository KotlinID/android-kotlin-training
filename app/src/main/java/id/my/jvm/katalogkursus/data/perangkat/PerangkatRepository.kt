package id.my.jvm.katalogkursus.data.perangkat

import android.os.Build
import id.my.jvm.katalogkursus.data.remote.api.PerangkatApi
import id.my.jvm.katalogkursus.data.remote.dto.HapusPerangkatRequest
import id.my.jvm.katalogkursus.data.remote.dto.PerangkatRequest
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.util.KatalogLog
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
 * Time: 05.57
 */

/** Mendaftarkan / mencabut token push perangkat di backend. Token tidak pernah dicatat ke log. */
@Singleton
class PerangkatRepository @Inject constructor(
    private val api: PerangkatApi,
    private val pushToken: PushTokenProvider,
) {
    /** Token yang diberikan, atau token saat ini dari Firebase. null = push tidak tersedia. */
    suspend fun tokenSekarang(token: String? = null): String? =
        token?.takeIf { it.isNotBlank() } ?: runCatching { pushToken.token() }.getOrNull()

    suspend fun daftar(token: String): AppResult<Unit> =
        safeCall(TAG) { api.daftar(PerangkatRequest(token = token, platform = PLATFORM, model = model())) }
            .also { if (it is AppResult.Ok) KatalogLog.berhasil(TAG, "Token push terdaftar di server") }

    suspend fun hapus(token: String): AppResult<Unit> =
        safeCall(TAG) { api.hapus(HapusPerangkatRequest(token)) }
            .also { if (it is AppResult.Ok) KatalogLog.berhasil(TAG, "Token push dicabut dari server") }

    private fun model(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(MAKS_MODEL)

    private companion object {
        const val TAG = "Perangkat"
        const val PLATFORM = "android"
        const val MAKS_MODEL = 100
    }
}
