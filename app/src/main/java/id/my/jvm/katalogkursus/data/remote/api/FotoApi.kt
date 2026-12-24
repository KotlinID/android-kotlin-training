package id.my.jvm.katalogkursus.data.remote.api

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.12
 */

/** Sesi 5: unggah foto profil sebagai multipart/form-data, part bernama `foto`. */
interface FotoApi {
    @Multipart
    @POST("profil/foto")
    suspend fun unggah(@Part foto: MultipartBody.Part)
}
