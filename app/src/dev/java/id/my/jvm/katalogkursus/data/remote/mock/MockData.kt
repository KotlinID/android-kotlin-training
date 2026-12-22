package id.my.jvm.katalogkursus.data.remote.mock

import id.my.jvm.katalogkursus.data.remote.dto.ArtikelDto
import id.my.jvm.katalogkursus.data.remote.dto.KursusDto
import id.my.jvm.katalogkursus.data.remote.dto.PenulisDto
import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.25
 */

/** Data untuk server tiruan: 48 artikel (cukup untuk beberapa halaman) dan katalog kursus Sesi 2. */
internal object MockData {

    /** Akun latihan; sama dengan data awal backend Ktor (Flyway V2 & V3). */
    data class Akun(val id: Int, val nama: String, val email: String, val password: String)

    private const val PASSWORD_YOPMAIL = "0nePiece2026!"

    val akun: List<Akun> = listOf(
        Akun(1, "Peserta Training", "peserta@contoh.id", "rahasia123"),
        Akun(2, "Kenny", "kenny@yopmail.com", PASSWORD_YOPMAIL),
        Akun(3, "Mawan", "mawan@yopmail.com", PASSWORD_YOPMAIL),
        Akun(4, "Arafit", "arafit@yopmail.com", PASSWORD_YOPMAIL),
        Akun(5, "Agil", "agil@yopmail.com", PASSWORD_YOPMAIL),
        Akun(6, "Hendi", "hendi@yopmail.com", PASSWORD_YOPMAIL),
    )

    fun cariAkun(email: String): Akun? = akun.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }

    fun akunById(id: Int): Akun? = akun.firstOrNull { it.id == id }

    private val topik = listOf(
        "Kotlin Coroutines" to "Kotlin",
        "Kotlin Flow" to "Kotlin",
        "Null Safety Kotlin" to "Kotlin",
        "Jetpack Compose" to "Android",
        "Navigation Compose" to "Android",
        "Hilt" to "Android",
        "Retrofit" to "Networking",
        "OkHttp Interceptor" to "Networking",
        "Paging 3" to "Android",
        "Material 3" to "UI/UX",
        "REST API" to "Networking",
        "JWT" to "Keamanan",
    )

    private val format = listOf(
        "Mengenal %s dari Nol",
        "Tips %s untuk Proyek Nyata",
        "Kesalahan Umum saat Memakai %s",
        "%s: Studi Kasus Aplikasi Katalog Kursus",
    )

    private val penulis = listOf("Ani Rahmawati", "Budi Santoso", "Citra Lestari", "Dimas Pratama")

    val artikel: List<ArtikelDto> = run {
        val terbaru = Instant.parse("2026-12-20T02:00:00Z")
        format.flatMapIndexed { f, pola ->
            topik.mapIndexed { t, (nama, kategori) -> Triple(f, t, pola.format(nama) to kategori) }
        }.mapIndexed { i, (f, t, judulKategori) ->
            val (judul, kategori) = judulKategori
            ArtikelDto(
                id = i + 1,
                judul = judul,
                ringkasan = "Ringkasan artikel tentang ${topik[t].first.lowercase()} untuk developer Android.",
                isi = isi(topik[t].first),
                kategori = kategori,
                penulis = PenulisDto(nama = penulis[(f + t) % penulis.size]),
                tags = listOf(kategori.lowercase(), "android").distinct(),
                publishedAt = terbaru.minus(i.toLong() * 19, ChronoUnit.HOURS).toString(),
            )
        }
    }

    val kursus: List<KursusDto> = FakeKursusRepository.DUMMY.map {
        KursusDto(
            id = it.id,
            judul = it.judul,
            kategori = it.kategori,
            jumlahMateri = it.jumlahMateri,
            level = it.level,
            harga = it.harga,
            hargaNormal = it.hargaNormal,
            peserta = it.peserta,
            deskripsi = it.deskripsi,
        )
    }

    private fun isi(topik: String) = """
        $topik adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

        Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

        Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.
    """.trimIndent()
}
