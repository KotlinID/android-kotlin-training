package id.my.jvm.katalogkursus.fake

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import id.my.jvm.katalogkursus.data.firebase.NoOpCrashReporter
import id.my.jvm.katalogkursus.data.perangkat.NoOpPushTokenProvider
import id.my.jvm.katalogkursus.data.perangkat.PushTokenProvider
import id.my.jvm.katalogkursus.di.FirebaseModule
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.CrashReporter
import id.my.jvm.katalogkursus.domain.monitoring.FirebaseStatus
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Singleton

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

/** Analytics palsu: mencatat event di memori agar bisa diperiksa test, tidak mengirim apa pun ke Firebase. */
class FakeAnalyticsTracker : AnalyticsTracker {
    val events = CopyOnWriteArrayList<Pair<String, Map<String, Any>>>()

    override fun event(nama: String, params: Map<String, Any>) {
        events += nama to params
    }
}

/**
 * Sesi 6 (slide 37): `@TestInstallIn` mengganti [FirebaseModule] untuk SEMUA instrumented test.
 * Test tidak bergantung pada google-services.json, tidak mengirim event/crash sungguhan,
 * dan analytics bisa diverifikasi lewat [FakeAnalyticsTracker].
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [FirebaseModule::class])
object FakeMonitoringModule {

    @Provides
    @Singleton
    fun firebaseStatus(): FirebaseStatus = object : FirebaseStatus {
        override val aktif = false
    }

    @Provides
    @Singleton
    fun fakeAnalytics(): FakeAnalyticsTracker = FakeAnalyticsTracker()

    @Provides
    fun analytics(fake: FakeAnalyticsTracker): AnalyticsTracker = fake

    @Provides
    @Singleton
    fun crashReporter(): CrashReporter = NoOpCrashReporter

    @Provides
    @Singleton
    fun pushToken(): PushTokenProvider = NoOpPushTokenProvider
}
