package id.my.jvm.katalogkursus.domain

import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.validation.ValidasiPendaftaran
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.20
 */
class ValidasiPendaftaranTest {

    @Test
    fun `nama minimal 3 karakter setelah trim`() {
        assertFalse(ValidasiPendaftaran.namaValid("  Bu "))
        assertTrue(ValidasiPendaftaran.namaValid("Budi"))
    }

    @Test
    fun `email harus berformat nama@domain`() {
        assertFalse(ValidasiPendaftaran.emailValid("budi@"))
        assertFalse(ValidasiPendaftaran.emailValid("budi.contoh.id"))
        assertTrue(ValidasiPendaftaran.emailValid("budi@contoh.id"))
    }

    @Test
    fun `level harus salah satu dari daftar level`() {
        assertFalse(ValidasiPendaftaran.levelValid("Expert"))
        assertTrue(ValidasiPendaftaran.levelValid("Menengah"))
    }

    @Test
    fun `pendaftaran valid bila semua aturan terpenuhi`() {
        assertTrue(ValidasiPendaftaran.valid(Pendaftaran(1, "Budi", "budi@contoh.id", "Pemula")))
        assertFalse(ValidasiPendaftaran.valid(Pendaftaran(1, "Budi", "budi@contoh.id", "")))
    }
}
