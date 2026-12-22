package id.my.jvm.katalogkursus.data.remote.interceptor

import id.my.jvm.katalogkursus.data.auth.TokenStore
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Request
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

/** Menyisipkan `Authorization: Bearer <token>` ke setiap request terproteksi (slide 49). */
class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.tanpaToken()) return chain.proceed(request)
        val token = tokenStore.accessToken() ?: return chain.proceed(request)
        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build(),
        )
    }

    companion object {
        private val PUBLIK = listOf("/auth/login", "/auth/refresh")

        /** Endpoint login & refresh tidak butuh token; header yang sudah ada tidak ditimpa. */
        fun Request.tanpaToken(): Boolean =
            header("Authorization") != null || PUBLIK.any { url.encodedPath.endsWith(it) }
    }
}
