package id.my.jvm.katalogkursus.alur

import android.content.Context
import android.util.Log
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.hilt.work.HiltWorkerFactory
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import id.my.jvm.katalogkursus.MainActivity
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.monitoring.Event
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.fake.FakeAnalyticsTracker
import id.my.jvm.katalogkursus.presentation.components.TestTag
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.50
 */

/**
 * Sesi 6 (slide 33, 36–37): integration test end-to-end di emulator.
 * Semua lapisan asli (Compose → ViewModel → Repository → Retrofit → Room) berjalan melawan
 * server tiruan flavor dev; hanya modul Firebase yang diganti [FakeMonitoringModule].
 *
 * Alur: login → Beranda → Detail kursus → Form pendaftaran → Snackbar sukses → event analytics.
 * Jalankan: `./gradlew connectedDevDebugAndroidTest` (flavor prod tidak punya server tiruan).
 */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
class AlurDaftarKursusTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    // Activity dibuka manual setelah WorkManager siap, jadi pakai compose rule tanpa Activity.
    @get:Rule(order = 1)
    val compose = createEmptyComposeRule()

    @Inject lateinit var workerFactory: HiltWorkerFactory

    @Inject lateinit var auth: AuthRepository

    @Inject lateinit var analytics: FakeAnalyticsTracker

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        hilt.inject()
        // HiltTestApplication tidak menjalankan App.workManagerConfiguration → siapkan WorkManager versi test.
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .setMinimumLoggingLevel(Log.DEBUG)
                .setExecutor(SynchronousExecutor())
                .build(),
        )
        // Mulai dari kondisi belum login, apa pun sisa sesi test sebelumnya.
        runBlocking { auth.logout() }
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    @Test
    fun loginLaluDaftarKursusMenampilkanSnackbarDanMencatatAnalytics() {
        // 1. Login dengan akun latihan server tiruan.
        compose.waitUntilExactlyOneExists(hasTestTag(TestTag.LOGIN_EMAIL), TIMEOUT)
        compose.onNodeWithTag(TestTag.LOGIN_EMAIL).performTextInput("peserta@contoh.id")
        compose.onNodeWithTag(TestTag.LOGIN_PASSWORD).performTextInput("rahasia123")
        compose.onNodeWithTag(TestTag.LOGIN_MASUK).performClick()

        // 2. Beranda: tunggu katalog dari API (server tiruan punya latensi), gulir ke kursus id=2.
        val kartu = hasTestTag(TestTag.kartuKursus(2))
        compose.waitUntilExactlyOneExists(hasTestTag(TestTag.BERANDA_DAFTAR), TIMEOUT)
        compose.onNodeWithTag(TestTag.BERANDA_DAFTAR).performScrollToNode(kartu)
        compose.onNode(kartu).performClick()

        // 3. Detail → tombol Daftar Kursus.
        val tombolDaftarKursus = hasText(context.getString(R.string.tombol_daftar_kursus))
        compose.waitUntilExactlyOneExists(tombolDaftarKursus, TIMEOUT)
        compose.onNode(tombolDaftarKursus).performClick()

        // 4. Form pendaftaran.
        compose.waitUntilExactlyOneExists(hasTestTag(TestTag.FORM_NAMA), TIMEOUT)
        compose.onNodeWithTag(TestTag.FORM_NAMA).performTextInput("Peserta Uji")
        compose.onNodeWithTag(TestTag.FORM_EMAIL).performTextInput("peserta.uji@contoh.id")
        compose.onNodeWithText("Menengah").performClick()
        compose.onNodeWithText(context.getString(R.string.label_setuju)).performClick()
        compose.onNodeWithTag(TestTag.FORM_DAFTAR).performClick()

        // 5. Kembali ke Detail dengan Snackbar sukses.
        compose.waitUntilExactlyOneExists(
            hasText(context.getString(R.string.pendaftaran_berhasil, "Kotlin Coroutines & Flow")),
            TIMEOUT,
        )

        // 6. Analytics tercatat tanpa nama/email (Sesi 5, slide 53).
        assertEquals(
            listOf(Event.DAFTAR_KURSUS to mapOf<String, Any>("kursus_id" to 2, "level" to "Menengah")),
            analytics.events.filter { it.first == Event.DAFTAR_KURSUS },
        )
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
