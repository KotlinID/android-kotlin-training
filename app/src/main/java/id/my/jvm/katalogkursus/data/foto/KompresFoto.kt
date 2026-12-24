package id.my.jvm.katalogkursus.data.foto

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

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
 * Sesi 5 (slide 70–71): foto kamera bisa 4000×3000 px / 5 MB. Sebelum diunggah, sisi terpanjang
 * diperkecil ke [SISI_MAKS] px, rotasi EXIF diterapkan, lalu disimpan JPEG [KUALITAS]%.
 * Panggil dari Dispatchers.Default: decode & encode bitmap adalah kerja CPU.
 */
object KompresFoto {
    const val SISI_MAKS = 1080
    const val KUALITAS = 80

    /**
     * inSampleSize pangkat 2 terbesar yang hasil decode-nya masih >= [sisiMaks] (decode hemat memori);
     * pengecilan presisi dilakukan sesudahnya.
     */
    fun sampleSize(lebar: Int, tinggi: Int, sisiMaks: Int = SISI_MAKS): Int {
        var sample = 1
        while (max(lebar, tinggi) / (sample * 2) >= sisiMaks) sample *= 2
        return sample
    }

    /** Ukuran akhir dengan rasio dipertahankan; foto kecil tidak diperbesar. */
    fun ukuranAkhir(lebar: Int, tinggi: Int, sisiMaks: Int = SISI_MAKS): Pair<Int, Int> {
        val terpanjang = max(lebar, tinggi)
        if (terpanjang <= sisiMaks) return lebar to tinggi
        val skala = sisiMaks.toFloat() / terpanjang
        return (lebar * skala).roundToInt().coerceAtLeast(1) to (tinggi * skala).roundToInt().coerceAtLeast(1)
    }

    /** Derajat rotasi dari tag orientasi EXIF (foto kamera sering disimpan miring + tag). */
    fun derajatRotasi(orientasi: Int): Int = when (orientasi) {
        ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_TRANSPOSE -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270, ExifInterface.ORIENTATION_TRANSVERSE -> 270
        else -> 0
    }

    /**
     * [buka] dipanggil beberapa kali (baca ukuran, baca EXIF, decode) karena stream tidak bisa diulang.
     * @return byte JPEG, atau null bila bukan gambar yang bisa dibaca.
     */
    fun kompres(buka: () -> InputStream?, sisiMaks: Int = SISI_MAKS, kualitas: Int = KUALITAS): ByteArray? {
        val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        // inJustDecodeBounds: decodeStream selalu mengembalikan null, hasilnya ada di outWidth/outHeight.
        (buka() ?: return null).use { BitmapFactory.decodeStream(it, null, batas) }
        if (batas.outWidth <= 0 || batas.outHeight <= 0) return null

        val orientasi = runCatching {
            buka()?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val opsi = BitmapFactory.Options().apply { inSampleSize = sampleSize(batas.outWidth, batas.outHeight, sisiMaks) }
        val asli = buka()?.use { BitmapFactory.decodeStream(it, null, opsi) } ?: return null
        val (w, h) = ukuranAkhir(asli.width, asli.height, sisiMaks)
        val matrix = Matrix().apply {
            postScale(w.toFloat() / asli.width, h.toFloat() / asli.height)
            postRotate(derajatRotasi(orientasi).toFloat())
        }
        val hasil = Bitmap.createBitmap(asli, 0, 0, asli.width, asli.height, matrix, true)
        return ByteArrayOutputStream().use { out ->
            hasil.compress(Bitmap.CompressFormat.JPEG, kualitas, out)
            if (hasil !== asli) hasil.recycle()
            asli.recycle()
            out.toByteArray()
        }
    }
}
