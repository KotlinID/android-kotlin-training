package id.my.jvm.katalogkursus.di

import javax.inject.Qualifier

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.21
 */

/** Base URL API; disediakan per flavor (src/dev & src/prod) oleh BaseUrlModule. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

/** OkHttpClient/Retrofit tanpa token & Authenticator — khusus refresh token. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TanpaAuth

/** Sesi 5: DataStore khusus token terenkripsi (file `sesi`), terpisah dari pengaturan. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SesiStore
