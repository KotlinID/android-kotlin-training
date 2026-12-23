package id.my.jvm.katalogkursus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import id.my.jvm.katalogkursus.data.local.entity.KursusEntity
import id.my.jvm.katalogkursus.data.local.entity.KursusFavoritEntity
import id.my.jvm.katalogkursus.data.local.entity.SinkronMeta
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.21
 */
@Dao
interface KursusDao {

    @Query("SELECT * FROM kursus ORDER BY judul COLLATE NOCASE")
    fun observeAll(): Flow<List<KursusEntity>>

    @Query("SELECT * FROM kursus WHERE id = :id")
    fun observe(id: Int): Flow<KursusEntity?>

    @Query("DELETE FROM kursus")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(kursus: List<KursusEntity>)

    /** Hapus + isi dalam satu transaksi: Flow pengamat hanya melihat data lama atau data baru, tidak pernah kosong. */
    @Transaction
    suspend fun gantiSemua(kursus: List<KursusEntity>) {
        hapusSemua()
        insertSemua(kursus)
    }

    @Query("SELECT kursus_id FROM kursus_favorit")
    fun observeFavorit(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM kursus_favorit WHERE kursus_id = :id)")
    suspend fun isFavorit(id: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun tambahFavorit(f: KursusFavoritEntity)

    @Query("DELETE FROM kursus_favorit WHERE kursus_id = :id")
    suspend fun hapusFavorit(id: Int)

    @Transaction
    suspend fun toggleFavorit(id: Int) {
        if (isFavorit(id)) hapusFavorit(id) else tambahFavorit(KursusFavoritEntity(id))
    }
}

@Dao
interface SinkronMetaDao {
    @Upsert
    suspend fun simpan(meta: SinkronMeta)

    @Query("SELECT waktu FROM sinkron_meta WHERE kunci = :kunci")
    fun observeWaktu(kunci: String): Flow<Long?>

    @Query("SELECT waktu FROM sinkron_meta WHERE kunci = :kunci")
    suspend fun waktu(kunci: String): Long?
}
