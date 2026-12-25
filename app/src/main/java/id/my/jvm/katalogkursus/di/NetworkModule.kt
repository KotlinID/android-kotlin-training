package id.my.jvm.katalogkursus.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.remote.NetworkJson
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.api.AuthApi
import id.my.jvm.katalogkursus.data.remote.api.FotoApi
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.api.PerangkatApi
import id.my.jvm.katalogkursus.data.remote.api.RefreshApi
import id.my.jvm.katalogkursus.data.remote.interceptor.AuthInterceptor
import id.my.jvm.katalogkursus.data.remote.interceptor.HeaderInterceptor
import id.my.jvm.katalogkursus.data.remote.interceptor.TokenAuthenticator
import id.my.jvm.katalogkursus.data.remote.interceptor.loggingInterceptor
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.22
 */

/**
 * Satu OkHttpClient & satu Retrofit untuk seluruh aplikasi (slide 35).
 *
 * Urutan interceptor = urutan eksekusi: Header → Auth → Logging (paling akhir, melihat request final).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val CACHE_HTTP = 20L * 1024 * 1024 // 20 MB (slide 42)

    @Provides
    @Singleton
    fun json(): Json = NetworkJson

    /** Klien dasar: timeout, cache HTTP, header umum, logging. Tanpa token. */
    @Provides
    @Singleton
    @TanpaAuth
    fun okHttpTanpaAuth(@ApplicationContext context: Context, header: HeaderInterceptor): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .cache(Cache(File(context.cacheDir, "http"), CACHE_HTTP))
        .addInterceptor(header)
        .addInterceptor(loggingInterceptor())
        .build()

    /**
     * Klien utama: turunan klien dasar (berbagi connection pool & cache) + AuthInterceptor + Authenticator.
     * AuthInterceptor disisipkan sebelum logging agar header Authorization (diredaksi) ikut tercatat.
     */
    @Provides
    @Singleton
    fun okHttp(@TanpaAuth dasar: OkHttpClient, auth: AuthInterceptor, authenticator: TokenAuthenticator): OkHttpClient = dasar.newBuilder()
        .apply { interceptors().add(1, auth) }
        .authenticator(authenticator)
        .build()

    /**
     * Sesi 6 (slide 67): `callFactory` + `dagger.Lazy` → OkHttpClient (cache di disk, inisialisasi TLS) baru dibuat
     * saat request pertama, bukan saat ViewModel disuntik di main thread. App juga memanaskannya di Dispatchers.IO.
     */
    @Provides
    @Singleton
    fun retrofit(@BaseUrl baseUrl: HttpUrl, client: dagger.Lazy<OkHttpClient>, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl) // wajib diakhiri "/"
        .callFactory { client.get().newCall(it) }
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    @TanpaAuth
    fun retrofitTanpaAuth(@BaseUrl baseUrl: HttpUrl, @TanpaAuth client: dagger.Lazy<OkHttpClient>, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .callFactory { client.get().newCall(it) }
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun authApi(retrofit: Retrofit): AuthApi = retrofit.create()

    @Provides
    @Singleton
    fun refreshApi(@TanpaAuth retrofit: Retrofit): RefreshApi = retrofit.create()

    @Provides
    @Singleton
    fun artikelApi(retrofit: Retrofit): ArtikelApi = retrofit.create()

    @Provides
    @Singleton
    fun kursusApi(retrofit: Retrofit): KursusApi = retrofit.create()

    @Provides
    @Singleton
    fun perangkatApi(retrofit: Retrofit): PerangkatApi = retrofit.create()

    @Provides
    @Singleton
    fun fotoApi(retrofit: Retrofit): FotoApi = retrofit.create()
}
