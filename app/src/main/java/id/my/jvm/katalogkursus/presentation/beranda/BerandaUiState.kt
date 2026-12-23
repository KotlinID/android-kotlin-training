package id.my.jvm.katalogkursus.presentation.beranda

import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Urutan

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.11
 */

/** Semua yang ditampilkan layar Beranda dalam satu objek immutable: UI = f(state). */
data class BerandaUiState(
    val isLoading: Boolean = false,
    /** Kursus yang tampil (sudah difilter & diurutkan oleh GetKursusAktifUseCase). */
    val kursus: List<Kursus> = emptyList(),
    val favorit: Set<Int> = emptySet(),
    val kategori: String = Kursus.SEMUA,
    val query: String = "",
    val cariAktif: Boolean = false,
    val urutan: Urutan = Urutan.JUDUL,
    val terpilihId: Int? = null,
    /** Sesi 4: sinkron katalog sedang berjalan (pull-to-refresh / revalidasi latar). */
    val menyegarkan: Boolean = false,
    /** Waktu sinkron terakhir (epoch millis); null = belum pernah. */
    val terakhirSinkron: Long? = null,
) {
    val terpilih: Kursus?
        get() = kursus.firstOrNull { it.id == terpilihId }
}
