package id.my.jvm.katalogkursus.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import id.my.jvm.katalogkursus.data.remote.NetworkJson
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.dto.ApiResponse
import id.my.jvm.katalogkursus.data.remote.dto.Meta
import id.my.jvm.katalogkursus.data.remote.dto.PesertaDto
import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.paging.PesertaPagingSource
import id.my.jvm.katalogkursus.data.remote.retrofit
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppException
import java.time.Instant
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
 * Time: 10.53
 */

class PesertaPagingSourceTest {

    private val server = MockWebServer()
    private lateinit var api: KursusApi

    @Before
    fun setUp() {
        server.start()
        api = server.retrofit().create()
    }

    @After
    fun tearDown() = server.shutdown()

    private fun halaman(ids: LongRange, page: Int, totalPages: Int, total: Int) = json(
        NetworkJson.encodeToString(
            ApiResponse(
                data = ids.map { PesertaDto(id = it, nama = "Peserta $it", email = "p$it@contoh.id", level = "Pemula") },
                meta = Meta(page, totalPages, total),
            ),
        ),
    )

    private fun pager(kursusId: Int = 2, onTotal: (Int) -> Unit = {}) =
        TestPager(PagingConfig(pageSize = PesertaPagingSource.PAGE_SIZE), PesertaPagingSource(api, kursusId, onTotal))

    @Test
    fun `halaman pertama memanggil endpoint kursus yang benar dan meneruskan total`() = runTest {
        server.enqueue(halaman(1L..10L, page = 1, totalPages = 2, total = 13))
        var total: Int? = null

        val hasil = pager(kursusId = 4) { total = it }.refresh() as LoadResult.Page

        assertEquals("/kursus/4/pendaftaran?page=1&size=10", server.takeRequest().path)
        assertEquals((1L..10L).toList(), hasil.data.map { it.id })
        assertNull(hasil.prevKey)
        assertEquals(2, hasil.nextKey)
        assertEquals(13, total)
    }

    @Test
    fun `halaman terakhir mengakhiri pagination`() = runTest {
        server.enqueue(halaman(1L..10L, page = 1, totalPages = 2, total = 13))
        server.enqueue(halaman(11L..13L, page = 2, totalPages = 2, total = 13))
        val pager = pager()

        pager.refresh()
        val akhir = pager.append() as LoadResult.Page

        assertEquals(
            "/kursus/2/pendaftaran?page=2&size=10",
            server.run {
                takeRequest()
                takeRequest().path
            },
        )
        assertEquals((11L..13L).toList(), akhir.data.map { it.id })
        assertEquals(1, akhir.prevKey)
        assertNull(akhir.nextKey)
    }

    @Test
    fun `token ditolak 401 menjadi LoadResult Error berisi AppException`() = runTest {
        server.enqueue(json("""{"code":"TOKEN_TIDAK_VALID","message":"Token tidak ada atau kedaluwarsa"}""", 401))

        val hasil = pager().refresh()

        assertTrue(hasil is LoadResult.Error)
        assertEquals(AppError.TIDAK_BERWENANG, ((hasil as LoadResult.Error).throwable as AppException).error)
    }

    @Test
    fun `mapper mengubah tanggal ISO-8601 dan menoleransi format salah`() {
        val valid = PesertaDto(id = 1, nama = "Kenny", terdaftarPada = "2026-12-23T08:15:00Z").toDomain()
        val rusak = PesertaDto(id = 2, nama = "Mawan", terdaftarPada = "23/12/2026").toDomain()

        assertEquals(Instant.parse("2026-12-23T08:15:00Z"), valid.terdaftarPada)
        assertNull(rusak.terdaftarPada)
    }
}
