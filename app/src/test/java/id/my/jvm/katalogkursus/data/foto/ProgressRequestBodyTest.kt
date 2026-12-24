package id.my.jvm.katalogkursus.data.foto

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import okio.BufferedSink
import okio.blackholeSink
import okio.buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.24
 */
class ProgressRequestBodyTest {

    private val isi = ByteArray(100_000) { it.toByte() }
    private val body = isi.toRequestBody("image/jpeg".toMediaType())

    @Test
    fun `progres naik sampai total dan isi tidak berubah`() {
        val laporan = mutableListOf<Long>()
        val progress = ProgressRequestBody(body) { terkirim, total ->
            assertEquals(isi.size.toLong(), total)
            laporan += terkirim
        }
        val tujuan = Buffer()
        // Bungkus Buffer agar diperlakukan seperti socket (bukan Buffer milik logging interceptor).
        val sink: BufferedSink = object : okio.ForwardingSink(tujuan) {}.buffer()
        progress.writeTo(sink)
        sink.flush()
        assertTrue(laporan.size > 1)
        assertEquals(laporan.sorted(), laporan)
        assertEquals(isi.size.toLong(), laporan.last())
        assertTrue(isi.contentEquals(tujuan.readByteArray()))
        assertEquals("image/jpeg", progress.contentType().toString())
        assertEquals(isi.size.toLong(), progress.contentLength())
    }

    @Test
    fun `tulisan ke Buffer logging tidak dihitung sebagai progres`() {
        var dipanggil = 0
        val progress = ProgressRequestBody(body) { _, _ -> dipanggil++ }
        progress.writeTo(Buffer())
        assertEquals(0, dipanggil)
        progress.writeTo(blackholeSink().buffer())
        assertTrue(dipanggil > 0)
    }
}
