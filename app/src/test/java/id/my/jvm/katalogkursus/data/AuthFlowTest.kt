package id.my.jvm.katalogkursus.data

import id.my.jvm.katalogkursus.data.auth.InMemoryTokenStore
import id.my.jvm.katalogkursus.data.auth.SesiManager
import id.my.jvm.katalogkursus.data.auth.Token
import id.my.jvm.katalogkursus.data.remote.api.AuthApi
import id.my.jvm.katalogkursus.data.remote.api.RefreshApi
import id.my.jvm.katalogkursus.data.remote.dto.LoginRequest
import id.my.jvm.katalogkursus.data.remote.interceptor.AuthInterceptor
import id.my.jvm.katalogkursus.data.remote.interceptor.TokenAuthenticator
import id.my.jvm.katalogkursus.data.remote.json
import id.my.jvm.katalogkursus.data.remote.retrofit
import javax.inject.Provider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.create

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.37
 */

/** AuthInterceptor + TokenAuthenticator diuji terhadap server HTTP sungguhan (MockWebServer, slide 44). */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthFlowTest {

    private val server = MockWebServer()
    private val tokenStore = InMemoryTokenStore()
    private val sesi = SesiManager()
    private lateinit var api: AuthApi

    private val profil = """{"id":1,"nama":"Peserta","email":"peserta@contoh.id"}"""

    @Before
    fun setUp() {
        server.start()
        val refreshApi = server.retrofit().create<RefreshApi>()
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, Provider { refreshApi }, sesi))
            .build()
        api = server.retrofit(client).create()
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `access token disisipkan sebagai Bearer`() = runTest {
        tokenStore.simpan(Token("A", "R"))
        server.enqueue(json(profil))

        api.profil()

        assertEquals("Bearer A", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `login tidak membawa header Authorization`() = runTest {
        tokenStore.simpan(Token("lama", "R"))
        server.enqueue(json("""{"access_token":"A","refresh_token":"R"}"""))

        api.login(LoginRequest("peserta@contoh.id", "rahasia123"))

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `401 memicu refresh lalu request diulang dengan token baru`() = runTest {
        tokenStore.simpan(Token("A", "R"))
        server.enqueue(json("""{"code":"TOKEN_TIDAK_VALID"}""", 401))
        server.enqueue(json("""{"access_token":"B","refresh_token":"R2"}"""))
        server.enqueue(json(profil))

        val hasil = api.profil()

        assertEquals("Peserta", hasil.nama)
        assertEquals("Bearer A", server.takeRequest().getHeader("Authorization"))
        val refresh = server.takeRequest()
        assertEquals("/auth/refresh", refresh.path)
        assertTrue(refresh.body.readUtf8().contains("\"R\""))
        assertEquals("Bearer B", server.takeRequest().getHeader("Authorization"))
        assertEquals(Token("B", "R2"), tokenStore.token.value)
    }

    @Test
    fun `refresh gagal menghapus sesi dan memberi tahu SesiManager`() = runTest {
        val events = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sesi.kedaluwarsa.collect { events += it } }
        tokenStore.simpan(Token("A", "R"))
        server.enqueue(json("{}", 401))
        server.enqueue(json("""{"code":"REFRESH_TIDAK_VALID"}""", 401))

        try {
            api.profil()
            fail("Seharusnya HttpException 401")
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }

        assertNull(tokenStore.token.value)
        assertEquals(1, events.size)
    }

    @Test
    fun `login dengan password salah tidak memicu refresh`() = runTest {
        server.enqueue(json("""{"code":"KREDENSIAL_SALAH"}""", 401))

        try {
            api.login(LoginRequest("peserta@contoh.id", "salah"))
            fail("Seharusnya HttpException 401")
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }

        assertEquals(1, server.requestCount)
    }
}
