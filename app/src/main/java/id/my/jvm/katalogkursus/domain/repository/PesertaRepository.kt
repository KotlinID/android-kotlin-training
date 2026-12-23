package id.my.jvm.katalogkursus.domain.repository

import androidx.paging.PagingData
import id.my.jvm.katalogkursus.domain.model.Peserta
import kotlinx.coroutines.flow.Flow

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

/** Daftar peserta per kursus (butuh login). */
interface PesertaRepository {
    /** @param onTotal dipanggil setiap halaman dimuat dengan jumlah total peserta dari server. */
    fun daftar(kursusId: Int, onTotal: (Int) -> Unit = {}): Flow<PagingData<Peserta>>
}
