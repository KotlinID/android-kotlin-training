package id.my.jvm.katalogkursus.data.local.entity

import androidx.room.DatabaseView
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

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
/** Tabel `grup` (versi 3, slide 51). Nama grup unik. */
@Entity(tableName = "grup", indices = [Index("nama", unique = true)])
data class GrupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
)

/** One-to-many (slide 51): Room menjalankan dua query lalu menggabungkannya → DAO wajib @Transaction. */
data class GrupDenganKontak(
    @Embedded val grup: GrupEntity,
    @Relation(parentColumn = "id", entityColumn = "grup_id")
    val kontak: List<KontakEntity>,
)

/** "Tabel virtual" ringkasan per grup (slide 55). Ikut terbarui saat tabel grup/kontak berubah. */
@DatabaseView(
    viewName = "RingkasanGrup",
    value = """
    SELECT g.id AS grupId, g.nama AS namaGrup, COUNT(k.id) AS jumlah
    FROM grup g LEFT JOIN kontak k ON k.grup_id = g.id
    GROUP BY g.id""",
)
data class RingkasanGrup(val grupId: Long, val namaGrup: String, val jumlah: Int)
