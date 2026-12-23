package id.my.jvm.katalogkursus.domain.validation

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.54
 */
/** Aturan isian kontak (slide 92): nama wajib, telepon 8–15 digit (boleh diawali +), email opsional tapi harus valid. */
object ValidasiKontak {
    private val TELEPON_REGEX = Regex("^\\+?[0-9]{8,15}$")
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    fun namaValid(nama: String): Boolean = nama.isNotBlank()

    /** Spasi & tanda hubung diabaikan agar "0812-3456 789" tetap diterima. */
    fun teleponValid(telepon: String): Boolean = normalisasiTelepon(telepon).matches(TELEPON_REGEX)

    fun emailValid(email: String): Boolean = email.isBlank() || email.trim().matches(EMAIL_REGEX)

    fun normalisasiTelepon(telepon: String): String = telepon.filterNot { it == ' ' || it == '-' }.trim()

    /** Nomor untuk wa.me: tanpa "+", awalan 0 diganti kode negara 62. */
    fun nomorWhatsApp(telepon: String): String {
        val n = normalisasiTelepon(telepon).removePrefix("+")
        return if (n.startsWith("0")) "62" + n.drop(1) else n
    }
}
