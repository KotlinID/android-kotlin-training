package id.my.jvm.katalogkursus.util

import android.os.StrictMode
import id.my.jvm.katalogkursus.BuildConfig

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 10.20
 */

/**
 * Sesi 6 (slide 67): StrictMode melaporkan pekerjaan berat di main thread (disk, jaringan) dan
 * resource yang bocor (Cursor/stream tidak ditutup, Activity tertahan). Hanya untuk build debug.
 *
 * penaltyLog → pelanggaran dicetak ke Logcat dengan tag `StrictMode` beserta stack trace-nya.
 * Filter Logcat: `package:mine tag:StrictMode`.
 */
object StrictModeDebug {

    fun aktifkan() {
        if (!BuildConfig.DEBUG) return
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .detectCustomSlowCalls()
                .penaltyLog()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .detectLeakedRegistrationObjects()
                .detectActivityLeaks()
                .penaltyLog()
                .build(),
        )
        KatalogLog.info("Debug", "StrictMode aktif (thread & VM policy, penaltyLog)")
    }
}
