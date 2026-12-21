package id.my.jvm.katalogkursus.presentation.form

import androidx.annotation.StringRes
import id.my.jvm.katalogkursus.domain.model.Kursus

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.13
 */

private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

fun namaValid(nama: String): Boolean = nama.trim().length >= 3
fun emailValid(email: String): Boolean = email.trim().matches(EMAIL_REGEX)

/** Seluruh field & status layar Form ada di satu objek. Event sukses disimpan sebagai state. */
data class FormUiState(
    val kursus: Kursus? = null,
    val nama: String = "",
    val email: String = "",
    val level: String = "",
    val setuju: Boolean = false,
    val mengirim: Boolean = false,
    val terdaftar: Boolean = false,
    @param:StringRes val pesanError: Int? = null,
) {
    val namaError: Boolean get() = nama.isNotEmpty() && !namaValid(nama)
    val emailError: Boolean get() = email.isNotEmpty() && !emailValid(email)
    val adaIsian: Boolean get() = nama.isNotEmpty() || email.isNotEmpty() || level.isNotEmpty() || setuju

    /** Tombol Daftar aktif hanya bila form valid dan tidak sedang mengirim (cegah klik ganda). */
    val bisaDaftar: Boolean
        get() = kursus != null && namaValid(nama) && emailValid(email) && level.isNotEmpty() && setuju && !mengirim
}
