package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.52
 */
/** Room adalah satu-satunya sumber data kontak (single source of truth). */
interface KontakRepository {
    fun daftar(query: String, hanyaFavorit: Boolean, urutan: UrutanKontak): Flow<List<Kontak>>

    fun observe(id: Long): Flow<Kontak?>

    /** Tambah (id = 0) atau ubah. Nomor yang sudah dipakai kontak lain → Err dengan field `telepon`. */
    suspend fun simpan(kontak: Kontak): AppResult<Long>

    suspend fun hapus(kontak: Kontak)

    suspend fun setFavorit(id: Long, favorit: Boolean)
}
