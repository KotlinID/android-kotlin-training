package id.my.jvm.katalogkursus.data.foto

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
import id.my.jvm.katalogkursus.data.notifikasi.Notifier
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.util.KatalogLog
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.12
 */

/**
 * Sesi 5 (slide 72–74): unggah foto profil di background. Offline → antre sampai ada internet;
 * gagal jaringan/server → dicoba ulang; progres dikirim ke layar (setProgress) dan notifikasi `upload`.
 */
@HiltWorker
class UploadFotoWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val foto: FotoRepository,
    private val notifier: Notifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val file = inputData.getString(KEY_FILE)?.let(::File)?.takeIf { it.exists() }
            ?: return Result.failure(workDataOf(KEY_ERROR to AppError.DATA_TIDAK_VALID.name))
        KatalogLog.mulai(TAG, "Unggah foto, percobaan ke-${runAttemptCount + 1}")
        var terakhir = -1
        val hasil = foto.unggah(file) { persen ->
            // Lapor tiap kelipatan 5% saja: setProgress & notifikasi tidak perlu ratusan kali.
            if (persen / 5 != terakhir / 5) {
                terakhir = persen
                notifier.progresUpload(persen)
                setProgressAsync(workDataOf(KEY_PERSEN to persen))
            }
        }
        return when (hasil) {
            is AppResult.Ok -> {
                file.delete()
                notifier.selesaiUpload(sukses = true)
                Result.success()
            }

            is AppResult.Err -> if (hasil.error in BISA_DICOBA_ULANG && runAttemptCount < MAKS_COBA) {
                notifier.progresUpload(null) // tampilkan "menunggu" selama jeda backoff
                Result.retry()
            } else {
                file.delete()
                notifier.selesaiUpload(sukses = false)
                Result.failure(workDataOf(KEY_ERROR to hasil.error.name))
            }
        }
    }

    companion object {
        const val NAMA_UNIK = "unggah-foto"
        const val KEY_FILE = "file"
        const val KEY_PERSEN = "persen"
        const val KEY_ERROR = "error"
        private const val TAG = "Foto"
        private const val MAKS_COBA = 5
        private val BISA_DICOBA_ULANG = setOf(AppError.JARINGAN, AppError.TIMEOUT, AppError.SERVER)

        /** REPLACE: memilih foto baru membatalkan unggahan lama yang belum selesai. */
        fun jadwalkan(workManager: WorkManager, file: File) {
            val request = OneTimeWorkRequestBuilder<UploadFotoWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .setInputData(workDataOf(KEY_FILE to file.absolutePath))
                .build()
            workManager.enqueueUniqueWork(NAMA_UNIK, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
