package id.my.jvm.katalogkursus.data

import id.my.jvm.katalogkursus.data.remote.interceptor.redaksiToken
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.35
 */

class SafeCallTest {

    private fun http(code: Int, body: String = "") =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    private suspend fun gagalDengan(e: Exception): AppResult<Nothing> = safeCall("test") { throw e }

    @Test
    fun `sukses dibungkus Ok`() = runTest {
        assertEquals(AppResult.Ok(42), safeCall("test") { 42 })
    }

    @Test
    fun `exception jaringan dipetakan ke AppError`() = runTest {
        assertEquals(AppResult.Err(AppError.TIMEOUT), gagalDengan(SocketTimeoutException()))
        assertEquals(AppResult.Err(AppError.JARINGAN), gagalDengan(UnknownHostException()))
        assertEquals(AppResult.Err(AppError.JARINGAN), gagalDengan(IOException()))
        assertEquals(AppResult.Err(AppError.PARSING), gagalDengan(SerializationException("rusak")))
    }

    @Test
    fun `status HTTP dipetakan ke AppError`() = runTest {
        assertEquals(AppError.TIDAK_BERWENANG, (gagalDengan(http(401)) as AppResult.Err).error)
        assertEquals(AppError.TIDAK_DITEMUKAN, (gagalDengan(http(404)) as AppResult.Err).error)
        assertEquals(AppError.SUDAH_TERDAFTAR, (gagalDengan(http(409)) as AppResult.Err).error)
        assertEquals(AppError.SERVER, (gagalDengan(http(503)) as AppResult.Err).error)
    }

    @Test
    fun `error per field dari body 422 ikut dibawa`() = runTest {
        val body = """{"code":"VALIDASI","message":"Validasi gagal","fields":{"email":"Email belum terdaftar"}}"""
        val hasil = gagalDengan(http(422, body)) as AppResult.Err
        assertEquals(AppError.DATA_TIDAK_VALID, hasil.error)
        assertEquals(mapOf("email" to "Email belum terdaftar"), hasil.fields)
    }

    @Test
    fun `body error yang bukan JSON tidak membuat crash`() = runTest {
        val hasil = gagalDengan(http(500, "<html>Bad Gateway</html>")) as AppResult.Err
        assertEquals(AppError.SERVER, hasil.error)
        assertEquals(emptyMap<String, String>(), hasil.fields)
    }

    @Test(expected = CancellationException::class)
    fun `CancellationException diteruskan, tidak ditelan`() = runTest {
        gagalDengan(CancellationException("dibatalkan"))
    }

    @Test
    fun `token dan password tidak tercetak di log`() {
        val log = redaksiToken("""{"access_token":"eyJabc","refresh_token":"r1","password":"rahasia123","email":"a@b.id"}""")
        assertEquals("""{"access_token":"██","refresh_token":"██","password":"██","email":"a@b.id"}""", log)
        assertFalse(log.contains("rahasia123"))
    }
}
