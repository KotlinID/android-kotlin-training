package id.my.jvm.katalogkursus.domain.validation

import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.17
 */

/** Aturan bisnis isian pendaftaran: Kotlin murni sehingga mudah di-unit test. */
object ValidasiPendaftaran {
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    fun namaValid(nama: String): Boolean = nama.trim().length >= 3

    fun emailValid(email: String): Boolean = email.trim().matches(EMAIL_REGEX)

    fun levelValid(level: String): Boolean = level in Kursus.LEVEL

    fun valid(p: Pendaftaran): Boolean = namaValid(p.nama) && emailValid(p.email) && levelValid(p.level)
}
