package id.my.jvm.katalogkursus.data.remote.api

import id.my.jvm.katalogkursus.data.remote.dto.ApiResponse
import id.my.jvm.katalogkursus.data.remote.dto.KursusDto
import id.my.jvm.katalogkursus.data.remote.dto.PendaftaranRequest
import id.my.jvm.katalogkursus.data.remote.dto.PesertaDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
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

interface KursusApi {
    @GET("kursus")
    suspend fun daftar(): ApiResponse<List<KursusDto>>

    /** 201 Created; 404 kursus tidak ada; 409 email sudah terdaftar. Status non-2xx → HttpException. */
    @POST("kursus/{id}/pendaftaran")
    suspend fun daftarPeserta(@Path("id") kursusId: Int, @Body body: PendaftaranRequest)

    /** Peserta satu kursus, terbaru lebih dulu. Butuh Bearer (AuthInterceptor); 404 kursus tidak ada. */
    @GET("kursus/{id}/pendaftaran")
    suspend fun peserta(
        @Path("id") kursusId: Int,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): ApiResponse<List<PesertaDto>>
}
