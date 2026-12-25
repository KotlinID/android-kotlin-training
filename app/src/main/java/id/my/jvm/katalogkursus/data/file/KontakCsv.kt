package id.my.jvm.katalogkursus.data.file

import id.my.jvm.katalogkursus.domain.validation.ValidasiKontak

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.17
 */
/** Satu baris CSV yang sudah lolos validasi. */
data class BarisCsv(
    val nama: String,
    val telepon: String,
    val email: String?,
    val alamat: String?,
    val favorit: Boolean,
    val grup: String?,
)

data class HasilBacaCsv(val valid: List<BarisCsv>, val dilewati: Int)

/**
 * Format CSV kontak (slide 97) — Kotlin murni agar mudah di-unit test.
 * Kolom: nama,telepon,email,alamat,favorit,grup. Nilai yang mengandung koma, kutip atau baris baru
 * dibungkus tanda kutip ganda (RFC 4180).
 */
object KontakCsv {
    val HEADER = listOf("nama", "telepon", "email", "alamat", "favorit", "grup")

    fun baris(nilai: List<String?>): String = nilai.joinToString(",") { escape(it.orEmpty()) }

    private fun escape(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + s.replace("\"", "\"\"") + "\"" else s

    /** Pecah satu baris menjadi kolom, menghormati tanda kutip. */
    fun pecah(line: String): List<String> {
        val hasil = mutableListOf<String>()
        val sb = StringBuilder()
        var dalamKutip = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                dalamKutip && c == '"' && line.getOrNull(i + 1) == '"' -> {
                    sb.append('"')
                    i++
                }

                c == '"' -> dalamKutip = !dalamKutip

                c == ',' && !dalamKutip -> {
                    hasil += sb.toString()
                    sb.clear()
                }

                else -> sb.append(c)
            }
            i++
        }
        hasil += sb.toString()
        return hasil
    }

    /**
     * Baca baris CSV: header dilewati, baris kosong diabaikan, baris tidak valid (nama kosong,
     * telepon salah format, email salah) dihitung sebagai "dilewati".
     */
    fun baca(lines: Sequence<String>): HasilBacaCsv {
        var dilewati = 0
        val valid = mutableListOf<BarisCsv>()
        lines.map { it.removePrefix("\uFEFF").trimEnd('\r') }
            .filter { it.isNotBlank() }
            .forEachIndexed { index, line ->
                val kolom = pecah(line).map { it.trim() }
                if (index == 0 && kolom.firstOrNull().equals("nama", ignoreCase = true)) return@forEachIndexed
                val nama = kolom.getOrNull(0).orEmpty()
                val telepon = ValidasiKontak.normalisasiTelepon(kolom.getOrNull(1).orEmpty())
                val email = kolom.getOrNull(2).orEmpty()
                if (!ValidasiKontak.namaValid(nama) || !ValidasiKontak.teleponValid(telepon) || !ValidasiKontak.emailValid(email)) {
                    dilewati++
                    return@forEachIndexed
                }
                valid += BarisCsv(
                    nama = nama,
                    telepon = telepon,
                    email = email.ifBlank { null },
                    alamat = kolom.getOrNull(3)?.ifBlank { null },
                    favorit = kolom.getOrNull(4).let {
                        it == "1" || it.equals("true", ignoreCase = true) ||
                            it.equals("ya", ignoreCase = true)
                    },
                    grup = kolom.getOrNull(5)?.ifBlank { null },
                )
            }
        return HasilBacaCsv(valid, dilewati)
    }
}
