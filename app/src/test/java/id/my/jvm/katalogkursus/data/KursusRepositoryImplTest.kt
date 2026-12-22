package id.my.jvm.katalogkursus.data

import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.retrofit
import id.my.jvm.katalogkursus.data.repository.KursusRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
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

class KursusRepositoryImplTest {

    private val server = MockWebServer()
    private lateinit var repo: KursusRepositoryImpl

    private val pendaftaran = Pendaftaran(kursusId = 1, nama = "Hendi", email = "hendi@contoh.id", level = "Pemula")

    @Before
    fun setUp() {
        server.start()
        repo = KursusRepositoryImpl(server.retrofit().create())
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `katalog dimuat sekali lalu dipetakan ke domain`() = runTest {
        server.enqueue(
            json("""{"data":[{"id":1,"judul":"Kotlin","kategori":"Kotlin","harga":100,"field_baru":"diabaikan"}]}"""),
        )

        val kursus = repo.observeAll().first()
        val lagi = repo.observe(1).first()

        assertEquals(1, kursus.size)
        assertEquals("Kotlin", lagi?.judul)
        assertEquals(100L, kursus.first().hargaNormal) // harga_normal tidak dikirim → sama dengan harga
        assertEquals(1, server.requestCount) // observe() memakai cache, bukan request baru
    }

    @Test
    fun `server error menghasilkan daftar kosong, bukan crash`() = runTest {
        server.enqueue(json("{}", 500))

        assertTrue(repo.observeAll().first().isEmpty())
    }

    @Test
    fun `pendaftaran sukses dan 409 dipetakan ke SUDAH_TERDAFTAR`() = runTest {
        server.enqueue(json("", 201))
        server.enqueue(json("""{"code":"SUDAH_TERDAFTAR"}""", 409))

        assertEquals(AppResult.Ok(Unit), repo.daftar(pendaftaran))
        assertEquals(AppResult.Err(AppError.SUDAH_TERDAFTAR), repo.daftar(pendaftaran))
        assertEquals("/kursus/1/pendaftaran", server.takeRequest().path)
    }
}
