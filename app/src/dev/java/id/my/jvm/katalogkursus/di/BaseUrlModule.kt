package id.my.jvm.katalogkursus.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.BuildConfig
import id.my.jvm.katalogkursus.data.remote.mock.MockApiServer
import javax.inject.Singleton
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.23
 */

/**
 * Flavor dev: MOCK_API = true → MockWebServer di dalam aplikasi (tanpa backend);
 * false → backend lokal di BASE_URL (http://10.0.2.2:8080/ dari emulator).
 */
@Module
@InstallIn(SingletonComponent::class)
object BaseUrlModule {

    @Provides
    @Singleton
    @BaseUrl
    fun baseUrl(server: MockApiServer): HttpUrl =
        if (BuildConfig.MOCK_API) server.mulai() else BuildConfig.BASE_URL.toHttpUrl()
}
