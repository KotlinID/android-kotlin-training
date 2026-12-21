package id.my.jvm.katalogkursus.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import id.my.jvm.katalogkursus.R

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
data class Kursus(
    val id: Int,
    val judul: String,
    val kategori: String,
    val jumlahMateri: Int,
    @param:DrawableRes val gambar: Int,
    val deskripsi: String,
    val level: String,
    val harga: Long,
    val hargaNormal: Long,
    val peserta: Int,
) {
    val gratis: Boolean get() = harga == 0L
    val diskon: Boolean get() = hargaNormal > harga
}

/** Pilihan urutan daftar kursus. */
enum class Urutan(@param:StringRes val label: Int) {
    JUDUL(R.string.urut_judul),
    TERMURAH(R.string.urut_termurah),
    TERPOPULER(R.string.urut_terpopuler);

    fun terapkan(daftar: List<Kursus>): List<Kursus> = when (this) {
        JUDUL -> daftar.sortedBy { it.judul }
        TERMURAH -> daftar.sortedBy { it.harga }
        TERPOPULER -> daftar.sortedByDescending { it.peserta }
    }
}

object DataKursus {
    const val SEMUA = "Semua"
    val kategori = listOf(SEMUA, "Kotlin", "Android", "UI/UX", "Backend")
    val level = listOf("Pemula", "Menengah", "Mahir")

    fun gambarUntuk(kategori: String): Int = when (kategori) {
        "Kotlin" -> R.drawable.ic_code
        "Android" -> R.drawable.ic_phone_android
        "UI/UX" -> R.drawable.ic_palette
        "Backend" -> R.drawable.ic_cloud
        else -> R.drawable.ic_school
    }

    private fun kursus(
        id: Int, judul: String, kategori: String, materi: Int, level: String,
        harga: Long, hargaNormal: Long, peserta: Int, deskripsi: String,
    ) = Kursus(id, judul, kategori, materi, gambarUntuk(kategori), deskripsi, level, harga, hargaNormal, peserta)

    val daftar: List<Kursus> = listOf(
        kursus(1, "Dasar Pemrograman Kotlin", "Kotlin", 24, "Pemula", 0, 0, 1250,
            "Mulai dari variabel, fungsi, null safety, hingga collection. Cocok untuk developer Java yang ingin beralih ke Kotlin dengan cepat dan idiomatis."),
        kursus(2, "Kotlin Coroutines & Flow", "Kotlin", 18, "Menengah", 249_000, 399_000, 640,
            "Pelajari suspend function, structured concurrency, Flow, StateFlow, dan penanganan error pada kode asinkron modern."),
        kursus(3, "Jetpack Compose untuk Pemula", "Android", 30, "Pemula", 199_000, 299_000, 980,
            "Bangun UI deklaratif dengan composable, modifier, layout, state, dan Material 3 langkah demi langkah."),
        kursus(4, "Arsitektur Aplikasi Android", "Android", 22, "Menengah", 349_000, 349_000, 410,
            "MVVM, Clean Architecture, Repository, Use Case, dan Dependency Injection dengan Hilt untuk aplikasi yang mudah dirawat."),
        kursus(5, "Room & DataStore", "Android", 14, "Menengah", 179_000, 249_000, 305,
            "Simpan data lokal dengan Room, migrasi skema, relasi tabel, serta preferensi dengan DataStore."),
        kursus(6, "Testing Aplikasi Android", "Android", 16, "Mahir", 299_000, 449_000, 190,
            "Unit test ViewModel, fake repository, UI test Compose, dan integrasi CI untuk menjaga kualitas aplikasi."),
        kursus(7, "Prinsip Desain UI Mobile", "UI/UX", 12, "Pemula", 0, 0, 870,
            "Hierarki visual, tipografi, warna, spacing, dan aksesibilitas untuk antarmuka mobile yang nyaman dipakai."),
        kursus(8, "Figma untuk Developer", "UI/UX", 10, "Pemula", 99_000, 149_000, 520,
            "Membaca desain, inspect ukuran & warna, serta menerjemahkan komponen Figma ke Compose."),
        kursus(9, "REST API dengan Ktor", "Backend", 20, "Menengah", 279_000, 279_000, 260,
            "Membuat REST API dengan Ktor: routing, serialization, autentikasi JWT, dan koneksi database."),
        kursus(10, "Spring Boot dengan Kotlin", "Backend", 26, "Mahir", 399_000, 599_000, 345,
            "Bangun backend production-ready dengan Spring Boot, Spring Data JPA, validasi, dan testing memakai Kotlin."),
    )
}
