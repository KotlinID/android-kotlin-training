package id.my.jvm.katalogkursus.data.remote.api

import id.my.jvm.katalogkursus.data.remote.dto.HapusPerangkatRequest
import id.my.jvm.katalogkursus.data.remote.dto.PerangkatRequest
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.POST

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.57
 */

/** Sesi 5: pendaftaran token push ke backend. Keduanya 204 No Content. */
interface PerangkatApi {
    @POST("perangkat")
    suspend fun daftar(@Body body: PerangkatRequest)

    /** @DELETE Retrofit tidak boleh ber-body, jadi pakai @HTTP dengan hasBody = true. */
    @HTTP(method = "DELETE", path = "perangkat", hasBody = true)
    suspend fun hapus(@Body body: HapusPerangkatRequest)
}
