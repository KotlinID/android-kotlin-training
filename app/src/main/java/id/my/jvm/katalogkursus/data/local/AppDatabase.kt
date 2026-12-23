package id.my.jvm.katalogkursus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity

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
 * Database lokal aplikasi (slide 35–37). `exportSchema = true` menulis app/schemas/<versi>.json
 * yang di-commit ke Git dan dipakai test migrasi. Setiap perubahan tabel WAJIB menaikkan [version].
 *
 * Riwayat versi:
 * - 1: tabel `kontak`
 * - 2: kolom `kontak.alamat` (MIGRATION_1_2, manual)
 */
@Database(
    entities = [KontakEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun kontakDao(): KontakDao

    companion object {
        const val NAMA = "katalog.db"
    }
}
