package id.my.jvm.katalogkursus.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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
/**
 * Cache katalog dari server (versi 4, slide 62–63). Primary key = id dari server, bukan autoGenerate,
 * sehingga sinkron ulang menimpa baris yang sama.
 */
@Entity(tableName = "kursus")
data class KursusEntity(
    @PrimaryKey val id: Int,
    val judul: String,
    val kategori: String,
    @ColumnInfo(name = "jumlah_materi") val jumlahMateri: Int,
    val level: String,
    val harga: Long,
    @ColumnInfo(name = "harga_normal") val hargaNormal: Long,
    val peserta: Int,
    val deskripsi: String,
)

/**
 * Favorit milik pengguna — tabel terpisah dari cache server: data server boleh diganti seluruhnya
 * saat sinkron, data buatan pengguna tidak ikut terhapus (slide 66: cache-only untuk data pengguna).
 */
@Entity(tableName = "kursus_favorit")
data class KursusFavoritEntity(@PrimaryKey @ColumnInfo(name = "kursus_id") val kursusId: Int)

/** Waktu sinkron terakhir per jenis data (slide 69). */
@Entity(tableName = "sinkron_meta")
data class SinkronMeta(@PrimaryKey val kunci: String, val waktu: Long)
