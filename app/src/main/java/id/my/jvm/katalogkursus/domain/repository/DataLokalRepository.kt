package id.my.jvm.katalogkursus.domain.repository

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.30
 */
/** Hak pengguna menghapus datanya (slide 85, UU PDP). */
interface DataLokalRepository {
    /** Hapus semua tabel Room, pengaturan DataStore & cache file. Sesi login tidak disentuh. */
    suspend fun hapusSemua()
}
