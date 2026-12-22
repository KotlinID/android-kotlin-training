package id.my.jvm.katalogkursus.domain.model

import java.time.Instant

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.20
 */

/** Model domain artikel: sudah bersih dari detail JSON (snake_case, String tanggal, nullable). */
data class Artikel(
    val id: Int,
    val judul: String,
    val ringkasan: String,
    val isi: String,
    val kategori: String,
    val penulis: String,
    val tags: List<String>,
    /** null bila server tidak mengirim tanggal atau formatnya tidak valid. */
    val terbit: Instant?,
)
