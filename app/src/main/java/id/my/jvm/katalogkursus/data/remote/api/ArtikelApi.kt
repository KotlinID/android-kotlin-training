package id.my.jvm.katalogkursus.data.remote.api

import id.my.jvm.katalogkursus.data.remote.dto.ApiResponse
import id.my.jvm.katalogkursus.data.remote.dto.ArtikelDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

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

interface ArtikelApi {
    /** GET /artikel?page=2&size=20&q=kotlin — @Query bernilai null tidak dikirim. */
    @GET("artikel")
    suspend fun daftar(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("q") q: String? = null,
    ): ApiResponse<List<ArtikelDto>>

    @GET("artikel/{id}")
    suspend fun detail(@Path("id") id: Int): ApiResponse<ArtikelDto>
}
