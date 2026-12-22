package id.my.jvm.katalogkursus.data.remote.interceptor

import android.os.Build
import id.my.jvm.katalogkursus.BuildConfig
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.18
 */

/** Header yang sama untuk semua request (slide 41). */
class HeaderInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("User-Agent", "KatalogKursus/${BuildConfig.VERSION_NAME} (Android ${Build.VERSION.RELEASE})")
            .header("Accept-Language", Locale.getDefault().toLanguageTag())
            .header("X-Request-Id", UUID.randomUUID().toString())
            .build()
        return chain.proceed(request)
    }
}
