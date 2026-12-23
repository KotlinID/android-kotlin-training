package id.my.jvm.katalogkursus.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import id.my.jvm.katalogkursus.data.local.dao.GrupDao
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.data.local.entity.RingkasanGrup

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
 * - 3: tabel `grup`, kolom `kontak.grup_id` + foreign key, view `RingkasanGrup` (AutoMigration, slide 46)
 */
@Database(
    entities = [KontakEntity::class, GrupEntity::class],
    views = [RingkasanGrup::class],
    version = 3,
    exportSchema = true,
    // Room membandingkan schemas/2.json dan 3.json lalu membuat SQL migrasinya sendiri.
    autoMigrations = [AutoMigration(from = 2, to = 3)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun kontakDao(): KontakDao

    abstract fun grupDao(): GrupDao

    companion object {
        const val NAMA = "katalog.db"
    }
}
