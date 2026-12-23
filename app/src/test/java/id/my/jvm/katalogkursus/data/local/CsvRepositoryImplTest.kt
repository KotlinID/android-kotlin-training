package id.my.jvm.katalogkursus.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.jvm.katalogkursus.data.file.CsvRepositoryImpl
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.domain.repository.HasilImpor
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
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
 * Time: 07.18
 */
@RunWith(RobolectricTestRunner::class)
class CsvRepositoryImplTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase

    @Before
    fun buka() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    }

    @After
    fun tutup() = db.close()

    @Test
    fun `export lalu import ke database lain mempertahankan grup dan melewati nomor ganda`() = runTest {
        val io = StandardTestDispatcher(testScheduler)
        val keluarga = db.grupDao().insert(GrupEntity(nama = "Keluarga"))
        db.kontakDao().upsert(KontakEntity(nama = "Hendi", telepon = "081111111", favorit = true, grupId = keluarga))
        db.kontakDao().upsert(KontakEntity(nama = "Agil", telepon = "082222222", alamat = "Bandung, Jabar"))

        val out = ByteArrayOutputStream()
        assertEquals(2, CsvRepositoryImpl(context, db, io).tulis(out))

        val tujuan = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        tujuan.kontakDao().upsert(KontakEntity(nama = "Sudah ada", telepon = "082222222"))
        val hasil = CsvRepositoryImpl(context, tujuan, io).baca(out.toByteArray().inputStream())

        assertEquals(HasilImpor(diimpor = 1, dilewati = 1), hasil)
        val hendi = tujuan.kontakDao().semua().first { it.nama == "Hendi" }
        assertEquals(true, hendi.favorit)
        assertEquals("Keluarga", tujuan.grupDao().ringkasan().first().single().namaGrup)
        assertEquals(hendi.grupId, tujuan.grupDao().ringkasan().first().single().grupId)
        tujuan.close()
    }
}
