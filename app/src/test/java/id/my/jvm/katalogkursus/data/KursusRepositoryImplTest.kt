package id.my.jvm.katalogkursus.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.jvm.katalogkursus.data.local.AppDatabase
import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.retrofit
import id.my.jvm.katalogkursus.data.repository.KursusRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.create

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.40
 */

/** Sesi 4: katalog offline-first — Room sebagai SSOT, API hanya memperbarui Room (slide 62–69). */
@RunWith(RobolectricTestRunner::class)
class KursusRepositoryImplTest {

    private val server = MockWebServer()
    private lateinit var db: AppDatabase
    private var jam = 1_000_000L

    private val pendaftaran = Pendaftaran(kursusId = 1, nama = "Hendi", email = "hendi@contoh.id", level = "Pemula")

    @Before
    fun setUp() {
        server.start()
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
        db.close()
    }

    private fun TestScope.repo() =
        KursusRepositoryImpl(server.retrofit().create(), db.kursusDao(), db.sinkronMetaDao(), backgroundScope) { jam }

    private fun satuKursus(judul: String = "Kotlin") =
        json("""{"data":[{"id":1,"judul":"$judul","kategori":"Kotlin","harga":100,"field_baru":"diabaikan"}]}""")

    @Test
    fun `refresh menyimpan katalog ke Room lalu TTL mencegah request ulang`() = runTest {
        server.enqueue(satuKursus())
        val repo = repo()

        assertEquals(AppResult.Ok(Unit), repo.refresh())
        assertEquals("Kotlin", repo.observe(1).first()?.judul)
        assertEquals(100L, repo.observeAll().first().first().hargaNormal) // harga_normal tidak dikirim → sama dengan harga
        assertEquals(jam, repo.terakhirSinkron().first())

        jam += 5 * 60_000 // 5 menit kemudian: masih segar
        assertEquals(AppResult.Ok(Unit), repo.refresh())
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `kedaluwarsa atau dipaksa mengambil ulang dari API`() = runTest {
        server.enqueue(satuKursus("Kotlin"))
        server.enqueue(satuKursus("Kotlin Lanjut"))
        server.enqueue(satuKursus("Kotlin Mahir"))
        val repo = repo()

        repo.refresh()
        jam += KursusRepositoryImpl.TTL_MS + 1
        repo.refresh()
        assertEquals("Kotlin Lanjut", repo.observe(1).first()?.judul)

        repo.refresh(paksa = true) // pull-to-refresh mengabaikan TTL
        assertEquals("Kotlin Mahir", repo.observe(1).first()?.judul)
        assertEquals(3, server.requestCount)
    }

    @Test
    fun `server error tidak menghapus data lama di Room`() = runTest {
        server.enqueue(satuKursus())
        server.enqueue(json("{}", 500))
        val repo = repo()

        repo.refresh()
        val gagal = repo.refresh(paksa = true)

        assertEquals(AppResult.Err(AppError.SERVER), gagal)
        assertEquals(listOf("Kotlin"), repo.observeAll().first().map { it.judul })
    }

    @Test
    fun `cache kosong dan server error menghasilkan daftar kosong, bukan crash`() = runTest {
        server.enqueue(json("{}", 500))
        val repo = repo()

        assertTrue(repo.refresh() is AppResult.Err)
        assertTrue(repo.observeAll().first().isEmpty())
        assertNull(repo.terakhirSinkron().first())
    }

    @Test
    fun `favorit tersimpan di Room dan bertahan setelah sinkron ulang`() = runTest {
        server.enqueue(satuKursus())
        server.enqueue(satuKursus("Kotlin Baru"))
        val repo = repo()
        repo.refresh()

        repo.toggleFavorit(1)
        repo.refresh(paksa = true) // tabel kursus diganti seluruhnya
        assertEquals(setOf(1), repo.observeFavorit().first())

        repo.toggleFavorit(1)
        assertTrue(repo.observeFavorit().first().isEmpty())
    }

    @Test
    fun `pendaftaran sukses dan 409 dipetakan ke SUDAH_TERDAFTAR`() = runTest {
        server.enqueue(json("", 201))
        server.enqueue(json("""{"code":"SUDAH_TERDAFTAR"}""", 409))
        val repo = repo()

        assertEquals(AppResult.Ok(Unit), repo.daftar(pendaftaran))
        assertEquals(AppResult.Err(AppError.SUDAH_TERDAFTAR), repo.daftar(pendaftaran))
        assertEquals("/kursus/1/pendaftaran", server.takeRequest().path)
    }
}
