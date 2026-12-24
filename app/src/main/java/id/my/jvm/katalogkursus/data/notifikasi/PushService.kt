package id.my.jvm.katalogkursus.data.notifikasi

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import id.my.jvm.katalogkursus.data.perangkat.PerangkatSync
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.35
 */

/**
 * Penerima Firebase Cloud Messaging (slide 59–60). Hanya aktif bila app di-build dengan google-services.json.
 *
 * - Pesan dengan **notification payload** saat app di background ditampilkan otomatis oleh sistem
 *   (channel default `promo`, lihat meta-data di manifest); onMessageReceived tidak dipanggil.
 * - **Data payload** (atau app sedang di foreground) masuk ke onMessageReceived → [Notifier].
 */
@AndroidEntryPoint
class PushService : FirebaseMessagingService() {

    @Inject
    lateinit var notifier: Notifier

    @Inject
    lateinit var perangkat: PerangkatSync

    override fun onNewToken(token: String) {
        // Token adalah rahasia perangkat: jangan dicatat ke log. Service ini berumur pendek, jadi
        // pengiriman ke backend diserahkan ke WorkManager (tetap jalan walau proses dimatikan).
        KatalogLog.info("FCM", "Token baru diterima")
        perangkat.jadwalkanKirim(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        KatalogLog.mulai("FCM", "Pesan masuk: ${message.data.size} data, notification=${message.notification != null}")
        val pesan = PesanPush.dariData(
            data = message.data,
            judulCadangan = message.notification?.title,
            isiCadangan = message.notification?.body,
        )
        if (pesan == null) {
            KatalogLog.gagal("FCM", "Pesan tanpa judul diabaikan")
            return
        }
        notifier.tampilkan(pesan)
    }
}
