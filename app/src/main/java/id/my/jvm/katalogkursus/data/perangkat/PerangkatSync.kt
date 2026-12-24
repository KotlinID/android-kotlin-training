package id.my.jvm.katalogkursus.data.perangkat

import android.content.Context
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.withTimeoutOrNull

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

/** Pintu masuk dari login, logout, dan PushService. */
@Singleton
class PerangkatSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val perangkat: PerangkatRepository,
) {
    private val workManager get() = WorkManager.getInstance(context)

    /** Setelah login atau saat FCM memberi token baru. */
    fun jadwalkanKirim(token: String? = null) {
        KirimTokenWorker.jadwalkan(workManager, token)
        KatalogLog.info("Perangkat", "Kirim token dijadwalkan (WorkManager)")
    }

    /**
     * Saat logout, selagi access token masih berlaku: batalkan antrean kirim, lalu DELETE /perangkat.
     * Best effort dengan batas waktu: gagal atau offline tidak menghalangi logout.
     */
    suspend fun cabut() {
        workManager.cancelUniqueWork(KirimTokenWorker.NAMA_UNIK)
        withTimeoutOrNull(BATAS_MS) {
            perangkat.tokenSekarang()?.let { perangkat.hapus(it) }
        } ?: KatalogLog.info("Perangkat", "Cabut token dilewati (tidak ada token / waktu habis)")
    }

    private companion object {
        const val BATAS_MS = 5_000L
    }
}
