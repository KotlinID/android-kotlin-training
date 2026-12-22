package id.my.jvm.katalogkursus.data.remote.dto

import kotlinx.serialization.Serializable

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

/**
 * Format error dari server (slide 84), mis. HTTP 422:
 * `{"code":"VALIDASI","message":"...","fields":{"email":"Email belum terdaftar"}}`
 */
@Serializable
data class ErrorDto(
    val code: String = "",
    val message: String = "",
    val fields: Map<String, String> = emptyMap(),
)
