package id.my.jvm.katalogkursus.data.foto

import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.buffer

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.12
 */

/**
 * Sesi 5 (slide 73): RequestBody yang melaporkan progres upload saat byte ditulis ke socket.
 *
 * HttpLoggingInterceptor (level BODY di debug) menulis body ke [Buffer] lebih dulu untuk dicatat;
 * penulisan ke Buffer itu tidak dihitung agar progres tidak melompat ke 100% lalu mulai lagi.
 */
class ProgressRequestBody(
    private val delegate: RequestBody,
    private val onProgress: (terkirim: Long, total: Long) -> Unit,
) : RequestBody() {

    override fun contentType(): MediaType? = delegate.contentType()

    override fun contentLength(): Long = delegate.contentLength()

    override fun writeTo(sink: BufferedSink) {
        if (sink is Buffer) {
            delegate.writeTo(sink)
            return
        }
        val total = contentLength()
        var terkirim = 0L
        val penghitung = object : ForwardingSink(sink) {
            override fun write(source: Buffer, byteCount: Long) {
                super.write(source, byteCount)
                terkirim += byteCount
                onProgress(terkirim, total)
            }
        }.buffer()
        delegate.writeTo(penghitung)
        penghitung.flush()
    }
}
