package id.my.jvm.katalogkursus

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import id.my.jvm.katalogkursus.data.notifikasi.Notifier
import id.my.jvm.katalogkursus.domain.monitoring.FirebaseStatus
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.15
 */
@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var firebase: FirebaseStatus

    @Inject
    lateinit var notifier: Notifier

    override fun onCreate() {
        super.onCreate()
        // Sesi 5 (slide 11): SDK global siap sejak Application.onCreate(). Firebase menginisialisasi diri
        // lewat ContentProvider-nya sendiri, jadi di sini cukup memeriksa hasilnya.
        KatalogLog.info("Firebase", if (firebase.aktif) "Aktif" else "Tidak aktif (google-services.json tidak ada)")
        // Sesi 5 (slide 56): channel wajib ada sebelum notifikasi pertama (Android 8+).
        notifier.buatChannel()
    }
}
