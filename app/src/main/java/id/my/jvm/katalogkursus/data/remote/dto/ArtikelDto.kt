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

/** Akhiran Dto: bentuknya mengikuti JSON API, bukan kebutuhan UI (slide 21, 25). */
@Serializable
data class ArtikelDto(
    val id: Int,
    val judul: String,
    val ringkasan: String = "",
    val isi: String = "",
    val kategori: String = "",
    val penulis: PenulisDto? = null,
    val tags: List<String> = emptyList(),
    @SerialName("cover_url") val coverUrl: String? = null,
    /** ISO-8601 UTC, mis. "2026-12-14T09:30:00Z". Diubah ke Instant di mapper. */
    @SerialName("published_at") val publishedAt: String? = null,
)

@Serializable
data class PenulisDto(
    val nama: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)
