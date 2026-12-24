package id.my.jvm.katalogkursus.data.notifikasi

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.41
 */
@RunWith(RobolectricTestRunner::class)
class PesanPushTest {

    @Test
    fun `data payload lengkap dibaca semua`() {
        val pesan = PesanPush.dariData(mapOf("judul" to "Kelas", "isi" to "Mulai", "kursus_id" to "4", "channel" to "pengingat"))
        assertEquals(PesanPush("Kelas", "Mulai", 4, KanalNotifikasi.PENGINGAT), pesan)
    }

    @Test
    fun `notification payload dipakai bila data kosong, channel tak dikenal jadi promo`() {
        val pesan = PesanPush.dariData(mapOf("channel" to "lain"), judulCadangan = "Promo", isiCadangan = "Diskon")
        assertEquals(PesanPush("Promo", "Diskon", null, KanalNotifikasi.PROMO), pesan)
    }

    @Test
    fun `tanpa judul diabaikan dan kursus_id tidak valid dibuang`() {
        assertNull(PesanPush.dariData(mapOf("isi" to "x")))
        assertNull(PesanPush.dariData(mapOf("judul" to "A", "kursus_id" to "abc"))!!.kursusId)
        assertNull(PesanPush.dariData(mapOf("judul" to "A", "kursus_id" to "-1"))!!.kursusId)
    }

    @Test
    fun `deep link custom scheme dan https dikenali`() {
        assertEquals("katalogkursus://kursus/7", DeepLink.kursus(7).toString())
        assertEquals(7, DeepLink.kursusId(Uri.parse("katalogkursus://kursus/7")))
        assertEquals(12, DeepLink.kursusId(Uri.parse("https://training.jvm.my.id/kursus/12")))
    }

    @Test
    fun `link lain bukan deep link kursus`() {
        assertNull(DeepLink.kursusId(null as Uri?))
        assertNull(DeepLink.kursusId(Uri.parse("https://contoh.id/kursus/1")))
        assertNull(DeepLink.kursusId(Uri.parse("https://training.jvm.my.id/artikel/1")))
        assertNull(DeepLink.kursusId(Uri.parse("katalogkursus://kursus/bukan-angka")))
    }

    @Test
    fun `intent dari notifikasi FCM sistem dibaca dari extra`() {
        val fcm = Intent().putExtra("google.message_id", "0:1").putExtra("kursus_id", "4")
        assertEquals(4, DeepLink.kursusId(fcm))
        assertTrue(DeepLink.dariNotifikasi(fcm))
        val biasa = Intent(Intent.ACTION_VIEW, Uri.parse("katalogkursus://kursus/9"))
        assertEquals(9, DeepLink.kursusId(biasa))
        assertFalse(DeepLink.dariNotifikasi(biasa))
    }
}
