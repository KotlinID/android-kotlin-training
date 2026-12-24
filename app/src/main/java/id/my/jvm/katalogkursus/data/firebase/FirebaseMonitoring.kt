package id.my.jvm.katalogkursus.data.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.CrashReporter
import id.my.jvm.katalogkursus.domain.monitoring.FirebaseStatus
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
 * Time: 05.02
 */

/**
 * Firebase menginisialisasi diri lewat ContentProvider bawaan (slide 51) bila resource dari
 * google-services.json ada. Tanpa file itu, [FirebaseApp.getApps] kosong dan semua pelacak jadi no-op.
 */
@Singleton
class FirebaseStatusImpl @Inject constructor(@ApplicationContext context: Context) : FirebaseStatus {
    override val aktif: Boolean = FirebaseApp.getApps(context).isNotEmpty()
}

class FirebaseAnalyticsTracker(private val analytics: FirebaseAnalytics) : AnalyticsTracker {
    override fun event(nama: String, params: Map<String, Any>) {
        val bundle = Bundle().apply {
            params.forEach { (k, v) ->
                when (v) {
                    is Int -> putLong(k, v.toLong())
                    is Long -> putLong(k, v)
                    is Double -> putDouble(k, v)
                    else -> putString(k, v.toString())
                }
            }
        }
        analytics.logEvent(nama, bundle)
        KatalogLog.info(FITUR, "Event $nama ${params.keys}")
    }
}

class FirebaseCrashReporter(private val crashlytics: FirebaseCrashlytics) : CrashReporter {
    override fun catat(e: Throwable) = crashlytics.recordException(e)
    override fun log(pesan: String) = crashlytics.log(pesan)
}

/** Dipakai saat Firebase tidak aktif: event hanya dicatat ke Logcat. */
object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun event(nama: String, params: Map<String, Any>) {
        KatalogLog.info(FITUR, "Event $nama (no-op, Firebase tidak aktif)")
    }
}

object NoOpCrashReporter : CrashReporter {
    override fun catat(e: Throwable) {
        KatalogLog.gagal(FITUR, "Error dilaporkan (no-op)", e)
    }

    override fun log(pesan: String) = Unit
}

private const val FITUR = "Firebase"
