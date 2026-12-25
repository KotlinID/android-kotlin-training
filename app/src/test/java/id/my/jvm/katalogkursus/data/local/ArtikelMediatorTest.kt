package id.my.jvm.katalogkursus.data.local

import android.content.Context
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.jvm.katalogkursus.data.local.entity.ArtikelEntity
import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.paging.ArtikelMediator
import id.my.jvm.katalogkursus.data.remote.retrofit
import java.time.Instant
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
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
 * Time: 07.27
 */
/** RemoteMediator (slide 74–75): halaman dari API disimpan ke Room beserta remote key-nya. */
@OptIn(ExperimentalPagingApi::class)
@RunWith(RobolectricTestRunner::class)
class ArtikelMediatorTest {

    private val server = MockWebServer()
    private lateinit var db: AppDatabase
    private var jam = 1_000_000L
    private val kosong = PagingState<Int, ArtikelEntity>(emptyList(), null, PagingConfig(10), 0)

    @Before
    fun buka() {
        server.start()
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tutup() {
        server.shutdown()
        db.close()
    }

    private fun mediator() = ArtikelMediator(server.retrofit().create(), db) { jam }

    private fun halaman(page: Int, total: Int, vararg id: Int) = json(
        """{"data":[${id.joinToString(",") {
            """{"id":$it,"judul":"Artikel $it","tags":["kotlin","room"],"published_at":"2026-12-14T09:30:00Z"}"""
        }}],
           "meta":{"page":$page,"total_pages":$total}}""",
    )

    @Test
    fun `refresh lalu append menyimpan halaman berurutan dan remote key`() = runTest {
        server.enqueue(halaman(1, 2, 11, 12))
        server.enqueue(halaman(2, 2, 13))
        val m = mediator()

        val r1 = m.load(LoadType.REFRESH, kosong)
        assertTrue(r1 is RemoteMediator.MediatorResult.Success && !r1.endOfPaginationReached)
        assertEquals(2, db.remoteKeyDao().get(ArtikelMediator.LABEL)?.nextPage)

        val r2 = m.load(LoadType.APPEND, kosong)
        assertTrue(r2 is RemoteMediator.MediatorResult.Success && r2.endOfPaginationReached)
        assertEquals(null, db.remoteKeyDao().get(ArtikelMediator.LABEL)?.nextPage)

        assertEquals(3, db.artikelDao().jumlah())
        val a = db.artikelDao().byId(13)!!
        assertEquals(10, a.urutan) // halaman 2, indeks 0 → (2-1)*10 + 0
        assertEquals(listOf("kotlin", "room"), a.tags) // TypeConverter List<String>
        assertEquals(Instant.parse("2026-12-14T09:30:00Z"), a.terbit) // TypeConverter Instant
        assertEquals(
            "/artikel?page=2&size=10",
            server.run {
                takeRequest()
                takeRequest().path
            },
        )
    }

    @Test
    fun `gagal jaringan mengembalikan Error tanpa menghapus cache`() = runTest {
        server.enqueue(halaman(1, 1, 11))
        server.enqueue(json("{}", 503))
        val m = mediator()
        m.load(LoadType.REFRESH, kosong)

        val r = m.load(LoadType.REFRESH, kosong)
        assertTrue(r is RemoteMediator.MediatorResult.Error)
        assertEquals(1, db.artikelDao().jumlah())
    }

    @Test
    fun `cache segar melewati refresh awal`() = runTest {
        server.enqueue(halaman(1, 1, 11))
        val m = mediator()
        assertEquals(RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH, m.initialize())

        m.load(LoadType.REFRESH, kosong)
        assertEquals(RemoteMediator.InitializeAction.SKIP_INITIAL_REFRESH, m.initialize())

        jam += ArtikelMediator.TTL_MS + 1
        assertEquals(RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH, m.initialize())
    }
}
