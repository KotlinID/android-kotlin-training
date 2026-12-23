package id.my.jvm.katalogkursus.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
 * Test migrasi (slide 43, 98): buat database versi lama dari schemas/<n>.json, isi data,
 * jalankan migrasi, lalu Room memvalidasi skema hasilnya sama dengan entity terbaru.
 */
@RunWith(RobolectricTestRunner::class)
class MigrasiTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun `migrasi 1 ke 2 mempertahankan data dan menambah kolom alamat`() {
        helper.createDatabase(DB, 1).use { db ->
            db.execSQL(
                "INSERT INTO kontak (nama, telepon, email, is_favorit, foto_path, dibuat) " +
                    "VALUES ('Kenny', '081234567801', 'kenny@yopmail.com', 1, NULL, 100)",
            )
        }

        helper.runMigrationsAndValidate(DB, 2, true, MIGRATION_1_2).use { db ->
            db.query("SELECT nama, telepon, is_favorit, alamat FROM kontak").use { c ->
                c.moveToFirst()
                assertEquals("Kenny", c.getString(0))
                assertEquals("081234567801", c.getString(1))
                assertEquals(1, c.getInt(2))
                assertNull(c.getString(3))
            }
        }
    }

    @Test
    fun `auto migrasi 2 ke 3 menambah grup tanpa menghapus kontak`() {
        helper.createDatabase(DB, 2).use { db ->
            db.execSQL(
                "INSERT INTO kontak (nama, telepon, is_favorit, dibuat, alamat) " +
                    "VALUES ('Mawan', '081234567802', 0, 200, 'Bandung')",
            )
        }

        // AutoMigration(2, 3) dari @Database dijalankan otomatis; validate membandingkan dengan schemas/3.json.
        helper.runMigrationsAndValidate(DB, 3, true).use { db ->
            db.query("SELECT nama, alamat, grup_id FROM kontak").use { c ->
                c.moveToFirst()
                assertEquals("Mawan", c.getString(0))
                assertEquals("Bandung", c.getString(1))
                assertTrue(c.isNull(2))
            }
            db.query("SELECT COUNT(*) FROM RingkasanGrup").use { c ->
                c.moveToFirst()
                assertEquals(0, c.getInt(0))
            }
        }
    }

    @Test
    fun `pengguna versi 1 langsung naik ke versi terbaru`() {
        helper.createDatabase(DB, 1).use { db ->
            db.execSQL("INSERT INTO kontak (nama, telepon, is_favorit, dibuat) VALUES ('Agil', '0812345678', 0, 1)")
        }
        // 1→2 manual, 2→3, 3→4 & 4→5 otomatis; hasil akhir divalidasi terhadap schemas/<terbaru>.json.
        helper.runMigrationsAndValidate(DB, VERSI_TERBARU, true, *SEMUA_MIGRASI).use { db ->
            db.query("SELECT COUNT(*) FROM kontak").use { c ->
                c.moveToFirst()
                assertEquals(1, c.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM kursus").use { c ->
                c.moveToFirst()
                assertEquals(0, c.getInt(0)) // cache katalog baru dibuat, kosong
            }
        }
    }

    private companion object {
        const val DB = "migrasi-test.db"
        const val VERSI_TERBARU = 5
    }
}
