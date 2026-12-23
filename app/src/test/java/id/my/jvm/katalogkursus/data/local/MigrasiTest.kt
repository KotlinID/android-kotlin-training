package id.my.jvm.katalogkursus.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    private companion object {
        const val DB = "migrasi-test.db"
    }
}
