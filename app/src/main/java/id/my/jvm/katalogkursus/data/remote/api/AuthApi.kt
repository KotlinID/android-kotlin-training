package id.my.jvm.katalogkursus.data.remote.api

import id.my.jvm.katalogkursus.data.remote.dto.LoginRequest
import id.my.jvm.katalogkursus.data.remote.dto.ProfilDto
import id.my.jvm.katalogkursus.data.remote.dto.RefreshRequest
import id.my.jvm.katalogkursus.data.remote.dto.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.15
 */

/** Endpoint autentikasi (slide 98). Retrofit membangun request dari anotasi; suspend = main-safe. */
interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    /** 204 No Content → Response<Unit>. */
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    @GET("profil")
    suspend fun profil(): ProfilDto
}

/**
 * Dipisah dari [AuthApi] dan dibuat dari OkHttpClient tanpa Authenticator,
 * agar refresh token yang gagal (401) tidak memicu refresh lagi tanpa henti.
 */
interface RefreshApi {
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenResponse
}
