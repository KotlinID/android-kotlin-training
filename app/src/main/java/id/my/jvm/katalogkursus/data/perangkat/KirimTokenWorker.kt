package id.my.jvm.katalogkursus.data.perangkat

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import id.my.jvm.katalogkursus.data.auth.TokenStore
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.util.KatalogLog
import java.util.concurrent.TimeUnit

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

/**
 * Sesi 5 (slide 38, 45): kirim token FCM ke POST /perangkat di background.
 *
 * WorkManager menjamin pekerjaan tetap jalan walau app ditutup: menunggu internet (constraint
 * CONNECTED), dan mencoba ulang dengan backoff eksponensial bila jaringan/server bermasalah.
 * Dependency disuntik Hilt lewat @HiltWorker + @AssistedInject.
 */
@HiltWorker
class KirimTokenWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val perangkat: PerangkatRepository,
    private val tokenStore: TokenStore,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Endpoint butuh login; token akan dikirim lagi setelah login berikutnya.
        if (tokenStore.accessToken() == null) {
            KatalogLog.info(TAG, "Belum login, kirim token dilewati")
            return Result.success()
        }
        val token = perangkat.tokenSekarang(inputData.getString(KEY_TOKEN))
        if (token == null) {
            KatalogLog.info(TAG, "Push tidak tersedia (Firebase tidak aktif)")
            return Result.success()
        }
        KatalogLog.mulai(TAG, "Kirim token push, percobaan ke-${runAttemptCount + 1}")
        return when (val hasil = perangkat.daftar(token)) {
            is AppResult.Ok -> Result.success()

            is AppResult.Err -> if (hasil.error in BISA_DICOBA_ULANG && runAttemptCount < MAKS_COBA) {
                Result.retry()
            } else {
                KatalogLog.gagal(TAG, "Kirim token berhenti: ${hasil.error}")
                Result.failure()
            }
        }
    }

    companion object {
        const val NAMA_UNIK = "kirim-token"
        const val KEY_TOKEN = "token"
        private const val TAG = "Perangkat"
        private const val MAKS_COBA = 5
        private val BISA_DICOBA_ULANG = setOf(AppError.JARINGAN, AppError.TIMEOUT, AppError.SERVER)

        /**
         * Unique work: login berulang atau token baru beruntun hanya menyisakan satu antrean (REPLACE).
         * token = null → worker mengambil token terbaru dari Firebase sendiri.
         */
        fun jadwalkan(workManager: WorkManager, token: String? = null) {
            val request = OneTimeWorkRequestBuilder<KirimTokenWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .setInputData(workDataOf(KEY_TOKEN to token))
                .build()
            workManager.enqueueUniqueWork(NAMA_UNIK, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
