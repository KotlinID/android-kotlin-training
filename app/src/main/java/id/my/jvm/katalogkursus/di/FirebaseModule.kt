package id.my.jvm.katalogkursus.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.messaging.FirebaseMessaging
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.firebase.FirebaseAnalyticsTracker
import id.my.jvm.katalogkursus.data.firebase.FirebaseCrashReporter
import id.my.jvm.katalogkursus.data.firebase.FirebaseStatusImpl
import id.my.jvm.katalogkursus.data.firebase.NoOpAnalyticsTracker
import id.my.jvm.katalogkursus.data.firebase.NoOpCrashReporter
import id.my.jvm.katalogkursus.data.perangkat.FirebasePushTokenProvider
import id.my.jvm.katalogkursus.data.perangkat.NoOpPushTokenProvider
import id.my.jvm.katalogkursus.data.perangkat.PushTokenProvider
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.CrashReporter
import id.my.jvm.katalogkursus.domain.monitoring.FirebaseStatus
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

/** Implementasi dipilih saat runtime: Firebase bila aktif, selain itu no-op (slide 14). */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun firebaseStatus(impl: FirebaseStatusImpl): FirebaseStatus = impl

    @Provides
    @Singleton
    fun analytics(@ApplicationContext context: Context, status: FirebaseStatus): AnalyticsTracker =
        if (status.aktif) FirebaseAnalyticsTracker(FirebaseAnalytics.getInstance(context)) else NoOpAnalyticsTracker

    @Provides
    @Singleton
    fun crashReporter(status: FirebaseStatus): CrashReporter =
        if (status.aktif) FirebaseCrashReporter(FirebaseCrashlytics.getInstance()) else NoOpCrashReporter

    @Provides
    @Singleton
    fun pushToken(status: FirebaseStatus): PushTokenProvider =
        if (status.aktif) FirebasePushTokenProvider(FirebaseMessaging.getInstance()) else NoOpPushTokenProvider
}
