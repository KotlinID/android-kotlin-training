package id.my.jvm.katalogkursus.domain

import id.my.jvm.katalogkursus.domain.validation.ValidasiKontak
import org.junit.Assert.assertEquals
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
 * Date: 23/12/26
 * Time: 06.56
 */
class ValidasiKontakTest {

    @Test
    fun `nama wajib diisi`() {
        assertFalse(ValidasiKontak.namaValid("   "))
        assertTrue(ValidasiKontak.namaValid("Agil"))
    }

    @Test
    fun `telepon 8 sampai 15 digit boleh diawali plus`() {
        assertTrue(ValidasiKontak.teleponValid("08123456"))
        assertTrue(ValidasiKontak.teleponValid("+6281234567890"))
        assertTrue(ValidasiKontak.teleponValid("0812-3456 789"))
        assertFalse(ValidasiKontak.teleponValid("0812345"))
        assertFalse(ValidasiKontak.teleponValid("0812345678901234"))
        assertFalse(ValidasiKontak.teleponValid("08abc45678"))
    }

    @Test
    fun `email opsional tetapi harus valid bila diisi`() {
        assertTrue(ValidasiKontak.emailValid(""))
        assertTrue(ValidasiKontak.emailValid("kenny@yopmail.com"))
        assertFalse(ValidasiKontak.emailValid("kenny@"))
    }

    @Test
    fun `nomor whatsapp memakai kode negara`() {
        assertEquals("6281234567", ValidasiKontak.nomorWhatsApp("0812-345 67"))
        assertEquals("6281234567", ValidasiKontak.nomorWhatsApp("+6281234567"))
    }
}
