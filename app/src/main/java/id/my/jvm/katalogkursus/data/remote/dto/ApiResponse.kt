package id.my.jvm.katalogkursus.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.14
 */

/** Envelope respons (slide 29): `{"success":true,"data":...,"meta":{...}}`. Dibuka di data layer. */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val data: T? = null,
    val meta: Meta? = null,
    val message: String? = null,
)

/** Informasi pagination dari server. */
@Serializable
data class Meta(
    val page: Int,
    @SerialName("total_pages") val totalPages: Int,
    val total: Int = 0,
)
