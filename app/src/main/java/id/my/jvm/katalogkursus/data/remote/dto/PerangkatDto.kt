package id.my.jvm.katalogkursus.data.remote.dto

import kotlinx.serialization.Serializable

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

/** Body POST /perangkat: token FCM perangkat milik pengguna yang login. */
@Serializable
data class PerangkatRequest(val token: String, val platform: String, val model: String)

/** Body DELETE /perangkat: hanya token milik pemanggil yang dihapus server. */
@Serializable
data class HapusPerangkatRequest(val token: String)
