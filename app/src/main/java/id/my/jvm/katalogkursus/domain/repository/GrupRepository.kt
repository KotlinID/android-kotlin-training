package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Grup
import id.my.jvm.katalogkursus.domain.model.Kontak
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.10
 */
interface GrupRepository {
    /** Semua grup + jumlah anggota (view RingkasanGrup). */
    fun ringkasan(): Flow<List<Grup>>

    /** Grup beserta anggotanya (relasi one-to-many); null bila grup sudah dihapus. */
    fun anggota(grupId: Long): Flow<Pair<Grup, List<Kontak>>?>

    /** Nama grup ganda → Err dengan field `nama`. */
    suspend fun tambah(nama: String): AppResult<Long>

    suspend fun hapus(grupId: Long)
}
