package id.my.jvm.katalogkursus.data.local

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.06
 */
/**
 * Migrasi manual (slide 39–42). Versi 1 → 2 menambah kolom `alamat` yang boleh NULL,
 * sehingga baris lama tetap valid dan tidak ada data yang hilang.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE kontak ADD COLUMN alamat TEXT")
    }
}

/** Semua migrasi manual, didaftarkan di DatabaseModule & test migrasi. */
val SEMUA_MIGRASI = arrayOf(MIGRATION_1_2)
