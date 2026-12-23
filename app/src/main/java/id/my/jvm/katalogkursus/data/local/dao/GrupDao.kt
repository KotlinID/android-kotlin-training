package id.my.jvm.katalogkursus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import id.my.jvm.katalogkursus.data.local.entity.GrupDenganKontak
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.RingkasanGrup
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.09
 */
@Dao
interface GrupDao {

    @Query("SELECT * FROM grup ORDER BY nama COLLATE NOCASE")
    fun semua(): Flow<List<GrupEntity>>

    @Query("SELECT * FROM grup")
    suspend fun semuaSekali(): List<GrupEntity>

    @Query("SELECT * FROM RingkasanGrup ORDER BY jumlah DESC, namaGrup COLLATE NOCASE")
    fun ringkasan(): Flow<List<RingkasanGrup>>

    @Transaction
    @Query("SELECT * FROM grup WHERE id = :id")
    fun grupDenganKontak(id: Long): Flow<GrupDenganKontak?>

    @Query("SELECT id FROM grup WHERE nama = :nama COLLATE NOCASE LIMIT 1")
    suspend fun idDenganNama(nama: String): Long?

    /** ABORT: nama ganda melempar SQLiteConstraintException (dicek dulu di repository). */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(grup: GrupEntity): Long

    /** Kontak anggota tidak ikut terhapus: foreign key SET_NULL mengosongkan grup_id-nya (slide 54). */
    @Query("DELETE FROM grup WHERE id = :id")
    suspend fun hapus(id: Long)
}
