package id.my.jvm.katalogkursus.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import id.my.jvm.katalogkursus.data.remote.NetworkJson
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.dto.ApiResponse
import id.my.jvm.katalogkursus.data.remote.dto.ArtikelDto
import id.my.jvm.katalogkursus.data.remote.dto.Meta
import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.paging.ArtikelPagingSource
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
 * Time: 03.39
 */

class ArtikelPagingSourceTest {

    private val server = MockWebServer()
    private lateinit var api: ArtikelApi

    @Before
    fun setUp() {
        server.start()
        api = server.retrofit().create()
    }

    @After
    fun tearDown() = server.shutdown()

    private fun halaman(ids: IntRange, page: Int, totalPages: Int) = json(
        NetworkJson.encodeToString(
            ApiResponse(data = ids.map { ArtikelDto(id = it, judul = "Artikel $it") }, meta = Meta(page, totalPages)),
        ),
    )

    private fun pager(query: String? = null) =
        TestPager(PagingConfig(pageSize = ArtikelPagingSource.PAGE_SIZE), ArtikelPagingSource(api, query))

    @Test
    fun `halaman pertama tanpa prevKey dan nextKey menunjuk halaman 2`() = runTest {
        server.enqueue(halaman(1..10, page = 1, totalPages = 2))

        val hasil = pager().refresh() as LoadResult.Page

        assertEquals((1..10).toList(), hasil.data.map { it.id })
        assertNull(hasil.prevKey)
        assertEquals(2, hasil.nextKey)
        assertEquals("/artikel?page=1&size=10", server.takeRequest().path)
    }

    @Test
    fun `halaman terakhir mengakhiri pagination`() = runTest {
        server.enqueue(halaman(1..10, page = 1, totalPages = 2))
        server.enqueue(halaman(11..15, page = 2, totalPages = 2))
        val pager = pager()

        pager.refresh()
        val akhir = pager.append() as LoadResult.Page

        assertEquals((11..15).toList(), akhir.data.map { it.id })
        assertEquals(1, akhir.prevKey)
        assertNull(akhir.nextKey)
    }

    @Test
    fun `query pencarian dikirim sebagai parameter q`() = runTest {
        server.enqueue(halaman(1..1, page = 1, totalPages = 1))

        pager(query = "kotlin").refresh()

        assertEquals("/artikel?page=1&size=10&q=kotlin", server.takeRequest().path)
    }

    @Test
    fun `server error menjadi LoadResult Error berisi AppException`() = runTest {
        server.enqueue(json("""{"code":"SERVER_ERROR"}""", 500))

        val hasil = pager().refresh()

        assertTrue(hasil is LoadResult.Error)
        assertEquals(AppError.SERVER, ((hasil as LoadResult.Error).throwable as AppException).error)
    }

    @Test
    fun `mapper mengubah tanggal ISO-8601 dan menoleransi format salah`() {
        val valid = ArtikelDto(id = 1, judul = "A", publishedAt = "2026-12-14T09:30:00Z").toDomain()
        val rusak = ArtikelDto(id = 2, judul = "B", publishedAt = "14/12/2026").toDomain()

        assertEquals(Instant.parse("2026-12-14T09:30:00Z"), valid.terbit)
        assertNull(rusak.terbit)
        assertEquals("", rusak.penulis)
    }
}
