package id.my.jvm.katalogkursus.data.perangkat

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import id.my.jvm.katalogkursus.data.auth.InMemoryTokenStore
import id.my.jvm.katalogkursus.data.auth.Token
import id.my.jvm.katalogkursus.data.remote.api.PerangkatApi
import id.my.jvm.katalogkursus.data.remote.retrofit
import id.my.jvm.katalogkursus.domain.model.AppResult
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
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
 * Date: 25/12/26
 * Time: 06.03
 */
@RunWith(RobolectricTestRunner::class)
class PerangkatTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var server: MockWebServer
    private lateinit var repo: PerangkatRepository
    private val tokenStore = InMemoryTokenStore()
    private var tokenFirebase: String? = "token-firebase"

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val api = server.retrofit().create<PerangkatApi>()
        repo = PerangkatRepository(
            api,
            object : PushTokenProvider {
                override suspend fun token(): String? = tokenFirebase
            },
        )
    }

    @After
    fun tearDown() = server.shutdown()

    private fun worker(token: String? = null): KirimTokenWorker = TestListenableWorkerBuilder<KirimTokenWorker>(context)
        .setInputData(workDataOf(KirimTokenWorker.KEY_TOKEN to token))
        .setWorkerFactory(object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, params: WorkerParameters): ListenableWorker =
                KirimTokenWorker(appContext, params, repo, tokenStore)
        })
        .build()

    @Test
    fun `daftar mengirim POST perangkat dengan token, platform dan model`() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        assertTrue(repo.daftar("abc") is AppResult.Ok)
        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertEquals("/perangkat", req.path)
        val body = req.body.readUtf8()
        assertTrue(body, body.contains("\"token\":\"abc\"") && body.contains("\"platform\":\"android\"") && body.contains("\"model\""))
    }

    @Test
    fun `hapus mengirim DELETE perangkat dengan body token`() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        assertTrue(repo.hapus("abc") is AppResult.Ok)
        val req = server.takeRequest()
        assertEquals("DELETE", req.method)
        assertEquals("""{"token":"abc"}""", req.body.readUtf8())
    }

    @Test
    fun `worker belum login tidak memanggil server`() = runTest {
        assertEquals(ListenableWorker.Result.success(), worker("abc").doWork())
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `worker tanpa token push selesai tanpa request`() = runTest {
        tokenStore.simpan(Token("akses", "refresh"))
        tokenFirebase = null
        assertEquals(ListenableWorker.Result.success(), worker().doWork())
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `worker memakai token input lalu sukses`() = runTest {
        tokenStore.simpan(Token("akses", "refresh"))
        server.enqueue(MockResponse().setResponseCode(204))
        assertEquals(ListenableWorker.Result.success(), worker("token-baru").doWork())
        assertTrue(server.takeRequest().body.readUtf8().contains("token-baru"))
    }

    @Test
    fun `server 503 dicoba ulang, 422 berhenti`() = runTest {
        tokenStore.simpan(Token("akses", "refresh"))
        server.enqueue(MockResponse().setResponseCode(503))
        assertEquals(ListenableWorker.Result.retry(), worker().doWork())
        server.enqueue(MockResponse().setResponseCode(422))
        assertEquals(ListenableWorker.Result.failure(), worker().doWork())
    }

    @Test
    fun `server tidak terjangkau dicoba ulang`() = runTest {
        tokenStore.simpan(Token("akses", "refresh"))
        server.shutdown() // koneksi ditolak → IOException → AppError.JARINGAN
        assertEquals(ListenableWorker.Result.retry(), worker().doWork())
    }
}
