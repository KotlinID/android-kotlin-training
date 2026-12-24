package id.my.jvm.katalogkursus

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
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
class App : Application(), Configuration.Provider, SingletonImageLoader.Factory {

    @Inject
    lateinit var firebase: FirebaseStatus

    @Inject
    lateinit var notifier: Notifier

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /** OkHttpClient utama (AuthInterceptor + Authenticator): GET /profil/foto butuh Bearer token. */
    @Inject
    lateinit var okHttp: dagger.Lazy<OkHttpClient>

    /** Sesi 5 (slide 68): Coil memakai OkHttp aplikasi, jadi berbagi token, cache HTTP, dan logging. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttp.get() })) }
            .build()

    /**
     * Sesi 5: WorkManager dibuat on-demand dengan HiltWorkerFactory agar @HiltWorker bisa disuntik.
     * Initializer bawaan WorkManager dimatikan di AndroidManifest.
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // Sesi 5 (slide 11): SDK global siap sejak Application.onCreate(). Firebase menginisialisasi diri
        // lewat ContentProvider-nya sendiri, jadi di sini cukup memeriksa hasilnya.
        KatalogLog.info("Firebase", if (firebase.aktif) "Aktif" else "Tidak aktif (google-services.json tidak ada)")
        // Sesi 5 (slide 56): channel wajib ada sebelum notifikasi pertama (Android 8+).
        notifier.buatChannel()
    }
}
