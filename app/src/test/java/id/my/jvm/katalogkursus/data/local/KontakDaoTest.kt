package id.my.jvm.katalogkursus.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.data.repository.KontakRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kontak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
 * Time: 06.53
 */
/** Test DAO di database in-memory (slide 60, 98): cepat, terisolasi, tanpa emulator. */
@RunWith(RobolectricTestRunner::class)
class KontakDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: KontakDao

    @Before
    fun buka() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries() // hanya untuk test
            .build()
        dao = db.kontakDao()
    }

    @After
    fun tutup() = db.close()

    private suspend fun isi() {
        dao.upsert(KontakEntity(nama = "Hendi", telepon = "081111111", dibuat = 1, favorit = true))
        dao.upsert(KontakEntity(nama = "agil", telepon = "082222222", dibuat = 3))
        dao.upsert(KontakEntity(nama = "Kenny", telepon = "083333333", dibuat = 2, favorit = true))
    }

    @Test
    fun `insert, update dan delete langsung terlihat di Flow`() = runTest {
        val id = dao.upsert(KontakEntity(nama = "Mawan", telepon = "0812345678"))
        assertEquals(listOf("Mawan"), dao.daftar("", false, "nama").first().map { it.nama })

        dao.upsert(dao.byId(id).first()!!.copy(nama = "Mawan B"))
        assertEquals("Mawan B", dao.byId(id).first()?.nama)

        dao.delete(dao.byId(id).first()!!)
        assertNull(dao.byId(id).first())
        assertTrue(dao.daftar("", false, "nama").first().isEmpty())
    }

    @Test
    fun `urutan nama tidak peka huruf besar dan terbaru dari waktu dibuat`() = runTest {
        isi()
        assertEquals(listOf("agil", "Hendi", "Kenny"), dao.daftar("", false, "nama").first().map { it.nama })
        assertEquals(listOf("agil", "Kenny", "Hendi"), dao.daftar("", false, "terbaru").first().map { it.nama })
    }

    @Test
    fun `cari nama atau nomor lalu filter favorit`() = runTest {
        isi()
        assertEquals(listOf("Hendi"), dao.daftar("hen", false, "nama").first().map { it.nama })
        assertEquals(listOf("Kenny"), dao.daftar("0833", false, "nama").first().map { it.nama })
        assertEquals(listOf("Hendi", "Kenny"), dao.daftar("", true, "nama").first().map { it.nama })

        dao.setFavorit(dao.idDenganTelepon("081111111")!!, false)
        assertEquals(listOf("Kenny"), dao.daftar("", true, "nama").first().map { it.nama })
    }

    @Test
    fun `nomor telepon unik ditolak repository`() = runTest {
        val repo = KontakRepositoryImpl(dao)
        val pertama = repo.simpan(Kontak(nama = "Arafit", telepon = "0899999999"))
        assertTrue(pertama is AppResult.Ok)

        val kedua = repo.simpan(Kontak(nama = "Orang lain", telepon = " 0899999999 "))
        assertEquals("Nomor sudah terdaftar", (kedua as AppResult.Err).fields["telepon"])
        assertEquals(1, dao.jumlah())

        // Mengedit kontak sendiri dengan nomor yang sama tetap boleh.
        val id = (pertama as AppResult.Ok).data
        assertTrue(repo.simpan(Kontak(id = id, nama = "Arafit F", telepon = "0899999999", dibuat = 5)) is AppResult.Ok)
        assertEquals("Arafit F", dao.byId(id).first()?.nama)
    }
}
