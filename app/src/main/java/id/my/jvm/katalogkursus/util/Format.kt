package id.my.jvm.katalogkursus.util

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.10
 */

private val rupiah: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
    maximumFractionDigits = 0
}

fun Long.toRupiah(): String = rupiah.format(this)

private val tanggalWaktu: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

/**
 * Waktu dari API (UTC) → zona pengguna hanya saat ditampilkan (slide 27).
 * `Instant.parse("2026-12-14T09:30:00Z").keTanggalLokal()` → "14 Des 2026, 16:30" di WIB.
 */
fun Instant.keTanggalLokal(zona: ZoneId = ZoneId.systemDefault()): String = atZone(zona).format(tanggalWaktu)
