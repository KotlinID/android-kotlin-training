package id.my.jvm.katalogkursus.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import id.my.jvm.katalogkursus.data.local.entity.ArtikelEntity
import id.my.jvm.katalogkursus.data.local.entity.RemoteKey

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.26
 */
@Dao
interface ArtikelDao {
    /** room-paging: PagingSource otomatis di-invalidate saat tabel artikel berubah (slide 56). */
    @Query("SELECT * FROM artikel ORDER BY urutan")
    fun pagingSource(): PagingSource<Int, ArtikelEntity>

    @Query("SELECT * FROM artikel WHERE id = :id")
    suspend fun byId(id: Int): ArtikelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(artikel: List<ArtikelEntity>)

    /** Detail dari API memperbarui isi tanpa mengubah posisinya di daftar. */
    @Query("UPDATE artikel SET isi = :isi WHERE id = :id")
    suspend fun perbaruiIsi(id: Int, isi: String)

    @Query("DELETE FROM artikel")
    suspend fun hapusSemua()

    @Query("SELECT COUNT(*) FROM artikel")
    suspend fun jumlah(): Int
}

@Dao
interface RemoteKeyDao {
    @Upsert
    suspend fun simpan(key: RemoteKey)

    @Query("SELECT * FROM remote_key WHERE label = :label")
    suspend fun get(label: String): RemoteKey?

    @Query("DELETE FROM remote_key WHERE label = :label")
    suspend fun hapus(label: String)
}
