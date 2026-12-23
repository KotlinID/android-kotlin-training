package id.my.jvm.katalogkursus.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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
 * Tabel `kontak` (slide 88, 91). Nomor telepon unik → Room membuat UNIQUE INDEX, sehingga nomor ganda
 * ditolak oleh database, bukan hanya oleh UI. Index `nama` mempercepat pencarian & pengurutan.
 *
 * Versi 3: `grup_id` → grup.id dengan onDelete SET_NULL (slide 54); kolom foreign key diberi index.
 */
@Entity(
    tableName = "kontak",
    foreignKeys = [
        ForeignKey(
            entity = GrupEntity::class,
            parentColumns = ["id"],
            childColumns = ["grup_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("telepon", unique = true), Index("nama"), Index("grup_id")],
)
data class KontakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val telepon: String,
    val email: String? = null,
    /** Versi 2 (MIGRATION_1_2). */
    val alamat: String? = null,
    @ColumnInfo(name = "is_favorit", defaultValue = "0") val favorit: Boolean = false,
    @ColumnInfo(name = "foto_path") val fotoPath: String? = null,
    /** Versi 3 (AutoMigration 2 → 3). */
    @ColumnInfo(name = "grup_id") val grupId: Long? = null,
    /** Waktu dibuat (epoch millis) — dasar urutan "terbaru". */
    val dibuat: Long = System.currentTimeMillis(),
)
