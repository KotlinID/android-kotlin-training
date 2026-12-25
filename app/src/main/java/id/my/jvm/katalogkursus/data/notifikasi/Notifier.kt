package id.my.jvm.katalogkursus.data.notifikasi

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.MainActivity
import id.my.jvm.katalogkursus.R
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
 * Time: 05.35
 */

/**
 * Satu pintu untuk membuat channel dan menampilkan notifikasi (slide 55–58).
 * Dipakai PushService (FCM), tombol uji di Pengaturan, dan nanti UploadWorker.
 */
@Singleton
class Notifier @Inject constructor(@ApplicationContext private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    /** Aman dipanggil berkali-kali: channel yang sudah ada tidak berubah (pengaturan pengguna dipertahankan). */
    fun buatChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = listOf(
            NotificationChannel(
                KanalNotifikasi.PENGINGAT.id,
                context.getString(R.string.kanal_pengingat),
                NotificationManager.IMPORTANCE_HIGH,
            )
                .apply { description = context.getString(R.string.kanal_pengingat_info) },
            NotificationChannel(KanalNotifikasi.UPLOAD.id, context.getString(R.string.kanal_upload), NotificationManager.IMPORTANCE_LOW)
                .apply { description = context.getString(R.string.kanal_upload_info) },
            NotificationChannel(KanalNotifikasi.PROMO.id, context.getString(R.string.kanal_promo), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = context.getString(R.string.kanal_promo_info) },
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannels(channel)
    }

    /** false bila izin/notifikasi dimatikan pengguna: aplikasi tetap jalan, notifikasi saja yang tidak tampil. */
    fun bolehTampil(): Boolean = manager.areNotificationsEnabled() &&
        (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            )

    fun tampilkan(pesan: PesanPush): Boolean {
        if (!bolehTampil()) {
            KatalogLog.info("Notifikasi", "Tidak ditampilkan: izin notifikasi tidak aktif")
            return false
        }
        val notifikasi = NotificationCompat.Builder(context, pesan.kanal.id)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle(pesan.judul)
            .setContentText(pesan.isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(pesan.isi))
            .setPriority(
                if (pesan.kanal ==
                    KanalNotifikasi.PENGINGAT
                ) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                },
            )
            .setContentIntent(intentBuka(pesan.kursusId))
            .setAutoCancel(true)
            .build()
        val id = pesan.kursusId ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        try {
            manager.notify(id, notifikasi)
        } catch (e: SecurityException) {
            KatalogLog.gagal("Notifikasi", "Izin dicabut saat menampilkan", e)
            return false
        }
        KatalogLog.berhasil("Notifikasi", "Tampil di channel ${pesan.kanal.id}, kursusId=${pesan.kursusId}")
        return true
    }

    /**
     * Sesi 5 (slide 74): notifikasi progres upload di channel `upload` (LOW: tanpa suara).
     * [persen] null = indeterminate (menunggu koneksi / jeda sebelum mencoba lagi).
     */
    fun progresUpload(persen: Int?) {
        if (!bolehTampil()) return
        val n = NotificationCompat.Builder(context, KanalNotifikasi.UPLOAD.id)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle(context.getString(R.string.notif_upload_judul))
            .setContentText(
                persen?.let {
                    context.getString(R.string.notif_upload_persen, it)
                } ?: context.getString(R.string.notif_upload_menunggu),
            )
            .setProgress(100, persen ?: 0, persen == null)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()
        tampilAman(ID_UPLOAD, n)
    }

    fun selesaiUpload(sukses: Boolean) {
        if (!bolehTampil()) return
        val n = NotificationCompat.Builder(context, KanalNotifikasi.UPLOAD.id)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle(context.getString(if (sukses) R.string.notif_upload_berhasil else R.string.notif_upload_gagal))
            .setContentIntent(intentBuka(null))
            .setAutoCancel(true)
            .build()
        tampilAman(ID_UPLOAD, n)
    }

    private fun tampilAman(id: Int, notifikasi: android.app.Notification) {
        try {
            manager.notify(id, notifikasi)
        } catch (e: SecurityException) {
            KatalogLog.gagal("Notifikasi", "Izin dicabut saat menampilkan", e)
        }
    }

    /** Tap notifikasi → MainActivity dengan deep link ke Detail (atau Beranda bila tanpa kursus). */
    private fun intentBuka(kursusId: Int?): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            if (kursusId != null) data = DeepLink.kursus(kursusId)
            putExtra(DeepLink.EXTRA_DARI_NOTIFIKASI, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            kursusId ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        /** Id tetap: progres upload memperbarui notifikasi yang sama, bukan menumpuk. */
        const val ID_UPLOAD = 1_000_001
    }
}
