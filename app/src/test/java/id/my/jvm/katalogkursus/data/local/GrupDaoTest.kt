package id.my.jvm.katalogkursus.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.data.repository.GrupRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppResult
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
 * Time: 07.11
 */
/** Relasi one-to-many, Database View & foreign key SET_NULL (slide 51, 54, 55). */
@RunWith(RobolectricTestRunner::class)
class GrupDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun buka() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tutup() = db.close()

    @Test
    fun `relasi, view ringkasan dan hapus grup mengosongkan grup_id`() = runTest {
        val grup = db.grupDao()
        val kontak = db.kontakDao()
        val keluarga = grup.insert(GrupEntity(nama = "Keluarga"))
        val kantor = grup.insert(GrupEntity(nama = "Kantor"))
        kontak.upsert(KontakEntity(nama = "Hendi", telepon = "081111111", grupId = keluarga))
        kontak.upsert(KontakEntity(nama = "Agil", telepon = "082222222", grupId = keluarga))
        val kennyId = kontak.upsert(KontakEntity(nama = "Kenny", telepon = "083333333", grupId = kantor))

        // @Relation: anggota grup Keluarga
        val relasi = grup.grupDenganKontak(keluarga).first()!!
        assertEquals(setOf("Hendi", "Agil"), relasi.kontak.map { it.nama }.toSet())

        // @DatabaseView: jumlah per grup, urut terbanyak
        assertEquals(listOf("Keluarga" to 2, "Kantor" to 1), grup.ringkasan().first().map { it.namaGrup to it.jumlah })

        // ForeignKey SET_NULL: kontak tetap ada, grup_id menjadi NULL
        grup.hapus(kantor)
        assertNull(kontak.byId(kennyId).first()!!.grupId)
        assertEquals(3, kontak.jumlah())
        assertNull(grup.grupDenganKontak(kantor).first())
    }

    @Test
    fun `nama grup ganda ditolak repository`() = runTest {
        val repo = GrupRepositoryImpl(db.grupDao())
        assertTrue(repo.tambah("Kantor") is AppResult.Ok)
        val ganda = repo.tambah(" kantor ")
        assertEquals("Grup \"kantor\" sudah ada", (ganda as AppResult.Err).fields["nama"])
    }
}
