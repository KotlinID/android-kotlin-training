package id.my.jvm.katalogkursus.data.foto

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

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
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE) // decode/encode bitmap sungguhan, bukan stub
class KompresFotoTest {

    @Test
    fun `sample size pangkat dua yang masih di atas batas`() {
        assertEquals(1, KompresFoto.sampleSize(1000, 800))
        assertEquals(2, KompresFoto.sampleSize(2160, 1620))
        assertEquals(2, KompresFoto.sampleSize(4000, 3000))
        assertEquals(4, KompresFoto.sampleSize(8000, 6000))
    }

    @Test
    fun `ukuran akhir menjaga rasio dan tidak memperbesar foto kecil`() {
        assertEquals(1080 to 810, KompresFoto.ukuranAkhir(4000, 3000))
        assertEquals(810 to 1080, KompresFoto.ukuranAkhir(3000, 4000))
        assertEquals(640 to 480, KompresFoto.ukuranAkhir(640, 480))
    }

    @Test
    fun `orientasi EXIF jadi derajat rotasi`() {
        assertEquals(90, KompresFoto.derajatRotasi(ExifInterface.ORIENTATION_ROTATE_90))
        assertEquals(180, KompresFoto.derajatRotasi(ExifInterface.ORIENTATION_ROTATE_180))
        assertEquals(270, KompresFoto.derajatRotasi(ExifInterface.ORIENTATION_ROTATE_270))
        assertEquals(0, KompresFoto.derajatRotasi(ExifInterface.ORIENTATION_NORMAL))
    }

    @Test
    fun `foto besar dikompres jadi JPEG sisi terpanjang 1080`() {
        val png = ByteArrayOutputStream().use {
            Bitmap.createBitmap(3000, 2000, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
            it.toByteArray()
        }
        val hasil = KompresFoto.kompres({ ByteArrayInputStream(png) })!!
        assertTrue("harus JPEG", hasil[0] == 0xFF.toByte() && hasil[1] == 0xD8.toByte())
        val opsi = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(hasil, 0, hasil.size, opsi)
        assertEquals(1080, opsi.outWidth)
        assertEquals(720, opsi.outHeight)
    }

    @Test
    fun `bukan gambar menghasilkan null`() {
        assertNull(KompresFoto.kompres({ ByteArrayInputStream("bukan gambar".toByteArray()) }))
    }
}
