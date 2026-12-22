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
 * Time: 03.15
 */

@Serializable
data class KursusDto(
    val id: Int,
    val judul: String,
    val kategori: String = "",
    @SerialName("jumlah_materi") val jumlahMateri: Int = 0,
    val level: String = "",
    /** Rupiah tanpa desimal. */
    val harga: Long = 0,
    @SerialName("harga_normal") val hargaNormal: Long = 0,
    val peserta: Int = 0,
    val deskripsi: String = "",
)

@Serializable
data class PendaftaranRequest(
    val nama: String,
    val email: String,
    val level: String,
)
