package id.my.jvm.katalogkursus.domain.validation

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.17
 */

/**
 * Validasi klien sebelum request (slide 87): umpan balik instan & mengurangi request yang pasti gagal.
 * Server tetap memvalidasi ulang.
 */
object ValidasiLogin {
    const val PASSWORD_MIN = 8

    fun emailValid(email: String): Boolean = ValidasiPendaftaran.emailValid(email)

    fun passwordValid(password: String): Boolean = password.length >= PASSWORD_MIN
}
