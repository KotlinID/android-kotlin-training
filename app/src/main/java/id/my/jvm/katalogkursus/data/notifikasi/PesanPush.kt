package id.my.jvm.katalogkursus.data.notifikasi

import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.35
 */

/** Tiga channel notifikasi (slide 56). Id tidak boleh diubah setelah rilis: pengaturan pengguna melekat di id. */
enum class KanalNotifikasi(val id: String) {
    PENGINGAT("pengingat"),
    UPLOAD("upload"),
    PROMO("promo");

    companion object {
        fun dari(id: String?): KanalNotifikasi = entries.firstOrNull { it.id == id } ?: PROMO
    }
}

/**
 * Isi satu notifikasi, apa pun sumbernya: data payload FCM, notification payload, atau tombol uji.
 *
 * Kontrak data payload dari backend/Firebase Console (slide 60):
 * `judul`, `isi`, `kursus_id` (opsional, untuk deep link), `channel` (pengingat | upload | promo).
 */
data class PesanPush(
    val judul: String,
    val isi: String,
    val kursusId: Int? = null,
    val kanal: KanalNotifikasi = KanalNotifikasi.PROMO,
) {
    companion object {
        /** null bila judul kosong: pesan tanpa judul tidak ditampilkan. */
        fun dariData(data: Map<String, String>, judulCadangan: String? = null, isiCadangan: String? = null): PesanPush? {
            val judul = data["judul"]?.takeIf { it.isNotBlank() } ?: judulCadangan?.takeIf { it.isNotBlank() } ?: return null
            return PesanPush(
                judul = judul,
                isi = data["isi"] ?: isiCadangan.orEmpty(),
                kursusId = data["kursus_id"]?.toIntOrNull()?.takeIf { it > 0 },
                kanal = KanalNotifikasi.dari(data["channel"]),
            )
        }
    }
}

/**
 * Deep link ke layar Detail (slide 61). Dua bentuk yang sama-sama dikenali NavHost:
 * - `katalogkursus://kursus/{id}`: custom scheme, selalu membuka aplikasi.
 * - `https://training.jvm.my.id/kursus/{id}`: App Link; tanpa assetlinks.json terverifikasi,
 *   Android 12+ membukanya di browser kecuali dipanggil eksplisit ke aplikasi ini.
 */
object DeepLink {
    const val BASE_SKEMA = "katalogkursus://kursus"
    const val BASE_WEB = "https://training.jvm.my.id/kursus"
    const val EXTRA_DARI_NOTIFIKASI = "dari_notifikasi"

    /** Extra yang ditambahkan FCM saat sistem menampilkan notification payload (app di background). */
    private const val EXTRA_FCM_MESSAGE_ID = "google.message_id"
    const val EXTRA_KURSUS_ID = "kursus_id"

    fun kursus(id: Int): Uri = "$BASE_SKEMA/$id".toUri()

    /** Ambil id kursus dari Uri deep link mana pun; null bila bukan link kursus. */
    fun kursusId(uri: Uri?): Int? {
        if (uri == null) return null
        val cocok = (uri.scheme == "katalogkursus" && uri.host == "kursus") ||
            (uri.scheme == "https" && uri.host == "training.jvm.my.id" && uri.pathSegments.firstOrNull() == "kursus")
        if (!cocok) return null
        return uri.lastPathSegment?.toIntOrNull()?.takeIf { it > 0 }
    }

    /**
     * Id kursus dari Intent: Uri deep link, atau extra `kursus_id` dari notifikasi FCM yang ditampilkan
     * sistem (data payload ikut sebagai extra String pada Intent launcher).
     */
    fun kursusId(intent: Intent?): Int? =
        kursusId(intent?.data) ?: intent?.getStringExtra(EXTRA_KURSUS_ID)?.toIntOrNull()?.takeIf { it > 0 }

    /** true bila Intent berasal dari tap notifikasi (buatan Notifier atau tampilan otomatis FCM). */
    fun dariNotifikasi(intent: Intent?): Boolean =
        intent?.getBooleanExtra(EXTRA_DARI_NOTIFIKASI, false) == true || intent?.hasExtra(EXTRA_FCM_MESSAGE_ID) == true
}
