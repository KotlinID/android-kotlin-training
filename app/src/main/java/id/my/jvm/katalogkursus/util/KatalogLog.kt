package id.my.jvm.katalogkursus.util

import android.util.Log

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.15
 */

/**
 * Satu pintu log aplikasi ke Logcat dengan tag tunggal [TAG], sehingga cukup satu filter:
 * `package:mine tag:KatalogKursus`.
 *
 * Format: `[Fitur] ▶ aksi dimulai`, `[Fitur] ✓ berhasil`, `[Fitur] ✗ gagal`, `[Fitur] • info`.
 * Jangan pernah mencatat data pribadi (nama, email, password, token).
 */
object KatalogLog {
    const val TAG = "KatalogKursus"

    /** Aksi dimulai, mis. membuka layar atau mengirim request. */
    fun mulai(fitur: String, pesan: String) {
        Log.i(TAG, "[$fitur] ▶ $pesan")
    }

    fun berhasil(fitur: String, pesan: String) {
        Log.i(TAG, "[$fitur] ✓ $pesan")
    }

    fun info(fitur: String, pesan: String) {
        Log.i(TAG, "[$fitur] • $pesan")
    }

    fun gagal(fitur: String, pesan: String, e: Throwable? = null) {
        Log.w(TAG, "[$fitur] ✗ $pesan", e)
    }
}
