package id.my.jvm.katalogkursus

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.45
 */

/**
 * Sesi 6 (slide 37): selama instrumented test, aplikasi dijalankan dengan [HiltTestApplication]
 * (bukan [App]) agar tiap test bisa mengganti modul Hilt dengan versi palsu.
 * Didaftarkan di `defaultConfig.testInstrumentationRunner` (app/build.gradle.kts).
 */
class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader?, className: String?, context: Context?): Application =
        super.newApplication(cl, HiltTestApplication::class.java.name, context)
}
