package id.my.jvm.katalogkursus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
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
/**
 * Akses tabel `kontak` (slide 31–34, 91). Fungsi yang mengembalikan Flow otomatis memancarkan ulang
 * setiap kali tabelnya berubah; fungsi `suspend` dijalankan Room di luar main thread.
 */
@Dao
interface KontakDao {

    /**
     * Satu query untuk pencarian, filter favorit & urutan. Nilai `:urut` dibandingkan di dalam CASE
     * karena nama kolom ORDER BY tidak boleh berupa parameter (bind argument).
     */
    @Query(
        """
        SELECT * FROM kontak
        WHERE (:q = '' OR nama LIKE '%' || :q || '%' OR telepon LIKE '%' || :q || '%')
          AND (:hanyaFavorit = 0 OR is_favorit = 1)
        ORDER BY
          CASE WHEN :urut = 'terbaru' THEN dibuat END DESC,
          nama COLLATE NOCASE ASC
        """,
    )
    fun daftar(q: String, hanyaFavorit: Boolean, urut: String): Flow<List<KontakEntity>>

    @Query("SELECT * FROM kontak WHERE id = :id")
    fun byId(id: Long): Flow<KontakEntity?>

    /** id kontak lain yang sudah memakai nomor ini (cek duplikat sebelum menyimpan). */
    @Query("SELECT id FROM kontak WHERE telepon = :telepon LIMIT 1")
    suspend fun idDenganTelepon(telepon: String): Long?

    /** Insert bila id baru, update bila id sudah ada. Mengembalikan rowId (−1 bila jalur update). */
    @Upsert
    suspend fun upsert(kontak: KontakEntity): Long

    @Query("UPDATE kontak SET is_favorit = :favorit WHERE id = :id")
    suspend fun setFavorit(id: Long, favorit: Boolean)

    @Delete
    suspend fun delete(kontak: KontakEntity)

    @Query("SELECT COUNT(*) FROM kontak")
    suspend fun jumlah(): Int

    /** Sekali baca (bukan Flow) untuk export CSV. */
    @Query("SELECT * FROM kontak ORDER BY nama COLLATE NOCASE")
    suspend fun semua(): List<KontakEntity>

    /** Import massal: nomor yang sudah ada diabaikan → id −1 pada hasil (slide 97). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSemua(kontak: List<KontakEntity>): List<Long>
}
