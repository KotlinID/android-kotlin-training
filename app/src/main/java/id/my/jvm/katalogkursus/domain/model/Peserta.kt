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
 * Time: 10.53
 */

/** Peserta yang sudah mendaftar ke sebuah kursus. */
data class Peserta(
    val id: Long,
    val nama: String,
    val email: String,
    val level: String,
    /** null bila server tidak mengirim tanggal atau formatnya tidak valid. */
    val terdaftarPada: Instant?,
)
