package id.my.jvm.katalogkursus.domain

import id.my.jvm.katalogkursus.domain.validation.ValidasiPendaftaran
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.10
 */

/**
 * Sesi 6 (slide 11): satu test, banyak data. Tiap baris tampil sebagai test terpisah di laporan,
 * jadi kasus yang gagal langsung terlihat (mis. `emailValid[budi@] → false`).
 */
@RunWith(Parameterized::class)
class ValidasiEmailParameterizedTest(
    private val email: String,
    private val harapan: Boolean,
) {

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "emailValid[{0}] → {1}")
        fun data(): List<Array<Any>> = listOf(
            arrayOf("budi@contoh.id", true),
            arrayOf("  budi@contoh.id  ", true), // di-trim dulu
            arrayOf("budi.santoso+kelas@mail.co.id", true),
            arrayOf("budi@", false),
            arrayOf("@contoh.id", false),
            arrayOf("budi.contoh.id", false),
            arrayOf("budi@contoh", false),
            arrayOf("", false),
        )
    }

    @Test
    fun `format email`() {
        assertEquals(harapan, ValidasiPendaftaran.emailValid(email))
    }
}
