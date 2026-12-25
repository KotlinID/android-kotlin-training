package id.my.jvm.katalogkursus.presentation.components

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.40
 */

/**
 * Sesi 6 (slide 32): penanda node untuk Compose UI test lewat `Modifier.testTag(...)`.
 * Dipakai untuk elemen yang teksnya berubah (bahasa, isi input) atau berulang di daftar,
 * sehingga test tidak bergantung pada teks tampilan. Elemen dengan teks unik tetap dicari lewat teksnya.
 */
object TestTag {
    const val LOGIN_EMAIL = "login_email"
    const val LOGIN_PASSWORD = "login_password"
    const val LOGIN_MASUK = "login_masuk"
    const val BERANDA_DAFTAR = "beranda_daftar"
    const val FORM_NAMA = "form_nama"
    const val FORM_EMAIL = "form_email"
    const val FORM_DAFTAR = "form_daftar"

    fun kartuKursus(id: Int) = "kartu_kursus_$id"
}
