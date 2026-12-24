package id.my.jvm.katalogkursus.domain.monitoring

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.02
 */

/**
 * Sesi 5 (slide 14): aplikasi hanya mengenal interface ini, bukan Firebase. Vendor bisa diganti
 * (Sentry, Mixpanel, ...) atau dimatikan (no-op) tanpa menyentuh ViewModel.
 *
 * Jangan pernah mengirim data pribadi (nama, email, nomor HP, token) sebagai parameter (slide 53).
 */
interface AnalyticsTracker {
    fun event(nama: String, params: Map<String, Any> = emptyMap())
}

interface CrashReporter {
    /** Error yang sudah ditangani tetapi perlu dilaporkan. */
    fun catat(e: Throwable)

    /** Jejak langkah (breadcrumb) yang ikut terkirim bersama laporan crash berikutnya. */
    fun log(pesan: String)
}

/** Nama event Analytics di satu tempat agar konsisten di semua layar. */
object Event {
    const val DAFTAR_KURSUS = "daftar_kursus"
    const val BUKA_NOTIFIKASI = "buka_notifikasi"
    const val UNGGAH_FOTO = "unggah_foto"
}

/** Status integrasi Firebase untuk ditampilkan di Pengaturan. */
interface FirebaseStatus {
    /** true bila app di-build dengan google-services.json dan FirebaseApp berhasil diinisialisasi. */
    val aktif: Boolean
}
