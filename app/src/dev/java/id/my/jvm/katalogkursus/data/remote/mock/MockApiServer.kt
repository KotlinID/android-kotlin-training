package id.my.jvm.katalogkursus.data.remote.mock

import android.content.Context
import android.net.ConnectivityManager
import androidx.core.content.getSystemService
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.data.remote.NetworkJson
import id.my.jvm.katalogkursus.data.remote.dto.ApiResponse
import id.my.jvm.katalogkursus.data.remote.dto.ErrorDto
import id.my.jvm.katalogkursus.data.remote.dto.HapusPerangkatRequest
import id.my.jvm.katalogkursus.data.remote.dto.LoginRequest
import id.my.jvm.katalogkursus.data.remote.dto.Meta
import id.my.jvm.katalogkursus.data.remote.dto.PendaftaranRequest
import id.my.jvm.katalogkursus.data.remote.dto.PerangkatRequest
import id.my.jvm.katalogkursus.data.remote.dto.PesertaDto
import id.my.jvm.katalogkursus.data.remote.dto.ProfilDto
import id.my.jvm.katalogkursus.data.remote.dto.RefreshRequest
import id.my.jvm.katalogkursus.data.remote.dto.TokenResponse
import id.my.jvm.katalogkursus.util.KatalogLog
import java.net.InetAddress
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.HttpUrl
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import okio.ByteString.Companion.encodeUtf8

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.27
 */

/**
 * Backend latihan tiruan (slide 44 & 98) yang berjalan di dalam aplikasi flavor dev.
 * Request tetap lewat HTTP sungguhan ke 127.0.0.1, sehingga interceptor, Authenticator,
 * logging, dan Network Inspector bekerja persis seperti terhadap server asli.
 *
 * Akun: peserta@contoh.id / rahasia123, serta kenny, mawan, arafit, agil, hendi @yopmail.com / 0nePiece2026!.
 * Access token berlaku [ACCESS_TTL_DETIK] detik
 * agar refresh token otomatis bisa diamati.
 *
 * Simulasi skenario gagal (slide 88):
 * - Perangkat offline (Wi-Fi & data mati) → koneksi diputus seperti server tak terjangkau.
 * - Cari "error500" → HTTP 500; cari "timeout" → respons lebih lama dari readTimeout OkHttp.
 */
@Singleton
class MockApiServer @Inject constructor(
    @ApplicationContext context: Context,
) : Dispatcher() {

    private val cm = context.getSystemService<ConnectivityManager>()

    private val server = MockWebServer().apply { dispatcher = this@MockApiServer }
    private data class Sesi(val akunId: Int, val kedaluwarsa: Long) // kedaluwarsa: epoch detik

    private val accessTokens = ConcurrentHashMap<String, Sesi>()
    private val refreshTokens = ConcurrentHashMap<String, Int>() // refresh token → id akun
    private val pendaftaran = ConcurrentHashMap.newKeySet<String>() // "kursusId|email"
    private val peserta = CopyOnWriteArrayList<Pair<Int, PesertaDto>>() // kursusId → peserta, urutan daftar
    private val idPeserta = AtomicLong()

    @Volatile
    private var url: HttpUrl? = null

    /** Menyalakan server sekali di thread IO (bind socket tidak boleh di main thread). */
    @Synchronized
    fun mulai(): HttpUrl = url ?: runBlocking {
        withContext(Dispatchers.IO) {
            server.start(InetAddress.getByName("127.0.0.1"), 0)
            server.url("/")
        }
    }.also {
        url = it
        KatalogLog.info("Server tiruan", "Berjalan di $it")
    }

    override fun dispatch(request: RecordedRequest): MockResponse {
        // Server ini ada di loopback sehingga tetap terjangkau saat offline; tiru perilaku server asli.
        if (cm?.activeNetwork == null) return MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST)
        val url = request.requestUrl ?: return error(400, "BAD_REQUEST", "URL tidak valid")
        val path = url.encodedPath.trimEnd('/')
        val method = request.method.orEmpty()
        return when {
            method == "POST" && path == "/auth/login" -> login(request.body.readUtf8())
            method == "POST" && path == "/auth/refresh" -> refresh(request.body.readUtf8())
            method == "POST" && path == "/auth/logout" -> terproteksi(request) { token ->
                accessTokens.remove(token)
                MockResponse().setResponseCode(204)
            }
            method == "GET" && path == "/profil" -> terproteksi(request) { token ->
                val akun = accessTokens[token]?.let { MockData.akunById(it.akunId) }
                    ?: return@terproteksi error(401, "TOKEN_TIDAK_VALID", "Token tidak ada atau kedaluwarsa")
                ok(ProfilDto(id = akun.id, nama = akun.nama, email = akun.email))
            }
            // Sesi 5: token push perangkat (sama dengan backend Ktor: 204, 422 bila tidak valid)
            method == "POST" && path == "/perangkat" -> terproteksi(request) { token ->
                daftarPerangkat(accessTokens.getValue(token).akunId, request.body.readUtf8())
            }
            method == "DELETE" && path == "/perangkat" -> terproteksi(request) { token ->
                hapusPerangkat(accessTokens.getValue(token).akunId, request.body.readUtf8())
            }
            method == "GET" && path == "/artikel" -> terproteksi(request) { daftarArtikel(url) }
            method == "GET" && path.startsWith("/artikel/") -> terproteksi(request) {
                val id = path.substringAfterLast('/').toIntOrNull()
                MockData.artikel.firstOrNull { it.id == id }?.let { ok(ApiResponse(data = it)) }
                    ?: error(404, "TIDAK_DITEMUKAN", "Artikel tidak ditemukan")
            }
            method == "GET" && path == "/kursus" -> ok(ApiResponse(data = MockData.kursus))
            method == "POST" && path.matches(Regex("/kursus/\\d+/pendaftaran")) ->
                daftarKursus(path.split('/')[2].toInt(), request.body.readUtf8())
            method == "GET" && path.matches(Regex("/kursus/\\d+/pendaftaran")) -> terproteksi(request) {
                daftarPeserta(path.split('/')[2].toInt(), url)
            }
            else -> error(404, "TIDAK_DITEMUKAN", "Endpoint $method $path tidak ada")
        }.setHeadersDelay(LATENSI_MS, TimeUnit.MILLISECONDS)
    }

    private fun login(body: String): MockResponse {
        val req = runCatching { NetworkJson.decodeFromString<LoginRequest>(body) }.getOrNull()
            ?: return error(400, "BAD_REQUEST", "Body tidak valid")
        val akun = MockData.cariAkun(req.email)
        return when {
            akun == null -> error(422, "VALIDASI", "Validasi gagal", mapOf("email" to "Email belum terdaftar"))
            req.password != akun.password -> error(401, "KREDENSIAL_SALAH", "Email atau password salah")
            else -> ok(terbitkanToken(akun))
        }
    }

    private fun refresh(body: String): MockResponse {
        val req = runCatching { NetworkJson.decodeFromString<RefreshRequest>(body) }.getOrNull()
        val akun = req?.let { refreshTokens.remove(it.refreshToken) }?.let(MockData::akunById)
        return if (akun != null) {
            ok(terbitkanToken(akun)) // rotasi: refresh token lama tidak berlaku lagi
        } else {
            error(401, "REFRESH_TIDAK_VALID", "Sesi berakhir, silakan login kembali")
        }
    }

    private fun daftarArtikel(url: HttpUrl): MockResponse {
        val q = url.queryParameter("q")?.trim().orEmpty()
        if (q == "error500") return error(500, "SERVER_ERROR", "Simulasi server error")
        if (q == "timeout") return ok(ApiResponse(data = emptyList<String>())).setBodyDelay(25, TimeUnit.SECONDS)
        val page = url.queryParameter("page")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val size = url.queryParameter("size")?.toIntOrNull()?.coerceIn(1, 50) ?: 10
        val hasil = MockData.artikel.filter {
            q.isEmpty() || it.judul.contains(q, ignoreCase = true) || it.ringkasan.contains(q, ignoreCase = true)
        }
        val totalPages = maxOf(1, (hasil.size + size - 1) / size)
        val data = hasil.drop((page - 1) * size).take(size)
        return ok(ApiResponse(data = data, meta = Meta(page = page, totalPages = totalPages, total = hasil.size)))
    }

    private fun daftarKursus(kursusId: Int, body: String): MockResponse {
        val req = runCatching { NetworkJson.decodeFromString<PendaftaranRequest>(body) }.getOrNull()
            ?: return error(400, "BAD_REQUEST", "Body tidak valid")
        return when {
            MockData.kursus.none { it.id == kursusId } -> error(404, "TIDAK_DITEMUKAN", "Kursus tidak ditemukan")
            !pendaftaran.add("$kursusId|${req.email.lowercase()}") ->
                error(409, "SUDAH_TERDAFTAR", "Email sudah terdaftar di kursus ini")
            else -> {
                val dto = PesertaDto(
                    id = idPeserta.incrementAndGet(),
                    nama = req.nama.trim(),
                    email = req.email.trim().lowercase(),
                    level = req.level,
                    terdaftarPada = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                )
                peserta += kursusId to dto
                MockResponse().setResponseCode(201)
            }
        }
    }

    /** Sama seperti server asli: terbaru lebih dulu, `size` 1–50, 404 bila kursus tidak ada. */
    private fun daftarPeserta(kursusId: Int, url: HttpUrl): MockResponse {
        if (MockData.kursus.none { it.id == kursusId }) return error(404, "TIDAK_DITEMUKAN", "Kursus tidak ditemukan")
        val page = url.queryParameter("page")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val size = url.queryParameter("size")?.toIntOrNull()?.coerceIn(1, 50) ?: 10
        val hasil = peserta.filter { it.first == kursusId }.map { it.second }.reversed()
        val totalPages = maxOf(1, (hasil.size + size - 1) / size)
        val data = hasil.drop((page - 1) * size).take(size)
        return ok(ApiResponse(data = data, meta = Meta(page = page, totalPages = totalPages, total = hasil.size)))
    }

    /** token push → id akun. Hanya di memori, seperti data mock lainnya. */
    private val perangkat = ConcurrentHashMap<String, Int>()

    private fun daftarPerangkat(akunId: Int, body: String): MockResponse {
        val req = runCatching { NetworkJson.decodeFromString<PerangkatRequest>(body) }.getOrNull()
            ?: return error(400, "BAD_REQUEST", "Body tidak valid")
        val salah = buildMap {
            if (req.token.isBlank()) put("token", "Token wajib diisi")
            if (req.token.length > MAKS_TOKEN) put("token", "Token maksimal $MAKS_TOKEN karakter")
            if (req.platform != "android") put("platform", "Platform harus android")
        }
        if (salah.isNotEmpty()) return error(422, "VALIDASI", "Validasi gagal", salah)
        perangkat[req.token] = akunId
        KatalogLog.info("MockApi", "POST /perangkat akun $akunId, total perangkat ${perangkat.size}")
        return MockResponse().setResponseCode(204)
    }

    /** Idempoten: token yang tidak ada atau milik akun lain tidak mengubah apa pun. */
    private fun hapusPerangkat(akunId: Int, body: String): MockResponse {
        val req = runCatching { NetworkJson.decodeFromString<HapusPerangkatRequest>(body) }.getOrNull()
            ?: return error(400, "BAD_REQUEST", "Body tidak valid")
        perangkat.remove(req.token, akunId)
        KatalogLog.info("MockApi", "DELETE /perangkat akun $akunId, total perangkat ${perangkat.size}")
        return MockResponse().setResponseCode(204)
    }

    /** Endpoint yang butuh `Authorization: Bearer <access token>` yang masih berlaku. */
    private inline fun terproteksi(request: RecordedRequest, blok: (String) -> MockResponse): MockResponse {
        val token = request.getHeader("Authorization")?.removePrefix("Bearer ")?.trim()
        val exp = token?.let(accessTokens::get)?.kedaluwarsa
        return if (token == null || exp == null || exp < sekarang()) {
            error(401, "TOKEN_TIDAK_VALID", "Token tidak ada atau kedaluwarsa")
        } else {
            blok(token)
        }
    }

    private fun terbitkanToken(akun: MockData.Akun): TokenResponse {
        val iat = sekarang()
        val exp = iat + ACCESS_TTL_DETIK
        val access = jwt(akun, iat, exp)
        val refresh = UUID.randomUUID().toString()
        accessTokens[access] = Sesi(akun.id, exp)
        refreshTokens[refresh] = akun.id
        return TokenResponse(accessToken = access, refreshToken = refresh, expiresIn = ACCESS_TTL_DETIK)
    }

    /** Token berbentuk JWT header.payload.signature (Base64URL) — signature palsu, hanya untuk latihan. */
    private fun jwt(akun: MockData.Akun, iat: Long, exp: Long): String {
        val header = """{"alg":"HS256","typ":"JWT"}"""
        val payload = buildJsonObject {
            put("sub", akun.id.toString())
            put("name", akun.nama)
            put("role", "student")
            put("jti", UUID.randomUUID().toString())
            put("iat", iat)
            put("exp", exp)
        }.toString()
        return listOf(header, payload, "mock-signature").joinToString(".") { it.encodeUtf8().base64Url().trimEnd('=') }
    }

    private inline fun <reified T> ok(body: T, code: Int = 200): MockResponse = MockResponse()
        .setResponseCode(code)
        .setHeader("Content-Type", "application/json; charset=utf-8")
        .setBody(NetworkJson.encodeToString(body))

    private fun error(code: Int, kode: String, pesan: String, fields: Map<String, String> = emptyMap()) =
        ok(ErrorDto(code = kode, message = pesan, fields = fields), code)

    private fun sekarang(): Long = System.currentTimeMillis() / 1000

    private companion object {
        const val ACCESS_TTL_DETIK = 120L
        const val LATENSI_MS = 600L
        const val MAKS_TOKEN = 255
    }
}
