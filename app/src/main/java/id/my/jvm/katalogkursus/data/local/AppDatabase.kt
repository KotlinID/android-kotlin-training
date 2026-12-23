package id.my.jvm.katalogkursus.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import id.my.jvm.katalogkursus.data.local.dao.ArtikelDao
import id.my.jvm.katalogkursus.data.local.dao.GrupDao
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.dao.KursusDao
import id.my.jvm.katalogkursus.data.local.dao.RemoteKeyDao
import id.my.jvm.katalogkursus.data.local.dao.SinkronMetaDao
import id.my.jvm.katalogkursus.data.local.entity.ArtikelEntity
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.data.local.entity.KursusEntity
import id.my.jvm.katalogkursus.data.local.entity.KursusFavoritEntity
import id.my.jvm.katalogkursus.data.local.entity.RemoteKey
import id.my.jvm.katalogkursus.data.local.entity.RingkasanGrup
import id.my.jvm.katalogkursus.data.local.entity.SinkronMeta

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
 * - 4: cache katalog `kursus`, `kursus_favorit`, `sinkron_meta` (AutoMigration, offline-first slide 62–69)
 * - 5: cache `artikel` + `remote_key` untuk Paging RemoteMediator (AutoMigration, slide 74–75)
 */
@Database(
    entities = [
        KontakEntity::class,
        GrupEntity::class,
        KursusEntity::class,
        KursusFavoritEntity::class,
        SinkronMeta::class,
        ArtikelEntity::class,
        RemoteKey::class,
    ],
    views = [RingkasanGrup::class],
    version = 5,
    exportSchema = true,
    // Room membandingkan schemas/<n>.json dan <n+1>.json lalu membuat SQL migrasinya sendiri.
    autoMigrations = [
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
    ],
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun kontakDao(): KontakDao

    abstract fun grupDao(): GrupDao

    abstract fun kursusDao(): KursusDao

    abstract fun sinkronMetaDao(): SinkronMetaDao

    abstract fun artikelDao(): ArtikelDao

    abstract fun remoteKeyDao(): RemoteKeyDao

    companion object {
        const val NAMA = "katalog.db"
    }
}
