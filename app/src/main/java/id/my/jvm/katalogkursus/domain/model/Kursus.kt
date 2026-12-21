package id.my.jvm.katalogkursus.domain.model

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

/** Model bisnis kursus: Kotlin murni, tanpa anotasi atau resource Android. */
data class Kursus(
    val id: Int,
    val judul: String,
    val kategori: String,
    val jumlahMateri: Int,
    val level: String,
    val harga: Long,
    val hargaNormal: Long,
    val peserta: Int,
    val deskripsi: String,
) {
    val gratis: Boolean get() = harga == 0L
    val diskon: Boolean get() = hargaNormal > harga

    companion object {
        const val SEMUA = "Semua"
        val KATEGORI = listOf(SEMUA, "Kotlin", "Android", "UI/UX", "Backend")
        val LEVEL = listOf("Pemula", "Menengah", "Mahir")
    }
}

/** Pilihan urutan daftar kursus. */
enum class Urutan {
    JUDUL, TERMURAH, TERPOPULER;

    fun terapkan(daftar: List<Kursus>): List<Kursus> = when (this) {
        JUDUL -> daftar.sortedBy { it.judul }
        TERMURAH -> daftar.sortedBy { it.harga }
        TERPOPULER -> daftar.sortedByDescending { it.peserta }
    }
}

/** Kriteria daftar kursus yang sedang tampil. */
data class FilterKursus(
    val kategori: String = Kursus.SEMUA,
    val query: String = "",
    val urutan: Urutan = Urutan.JUDUL,
) {
    fun terapkan(daftar: List<Kursus>): List<Kursus> = daftar
        .filter { kategori == Kursus.SEMUA || it.kategori == kategori }
        .filter { it.judul.contains(query.trim(), ignoreCase = true) }
        .let(urutan::terapkan)
}

/** Data pendaftaran peserta ke sebuah kursus. */
data class Pendaftaran(
    val kursusId: Int,
    val nama: String,
    val email: String,
    val level: String,
)
