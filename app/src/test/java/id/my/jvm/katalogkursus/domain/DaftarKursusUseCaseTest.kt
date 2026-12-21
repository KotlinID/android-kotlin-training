package id.my.jvm.katalogkursus.domain

import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.usecase.DaftarKursusUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
class DaftarKursusUseCaseTest {

    private val daftar = DaftarKursusUseCase(FakeKursusRepository(FakeKursusRepository.DUMMY, latencyMs = 0))
    private val valid = Pendaftaran(kursusId = 2, nama = "Budi Santoso", email = "budi@contoh.id", level = "Menengah")

    @Test
    fun `data tidak valid ditolak tanpa memanggil repository`() = runTest {
        val hasil = daftar(valid.copy(email = "budi@"))
        assertEquals(AppResult.Err(AppError.DATA_TIDAK_VALID), hasil)
    }

    @Test
    fun `pendaftaran valid berhasil`() = runTest {
        assertEquals(AppResult.Ok(Unit), daftar(valid))
    }

    @Test
    fun `email yang sama di kursus yang sama ditolak, spasi di-trim`() = runTest {
        daftar(valid)
        val hasil = daftar(valid.copy(email = "  BUDI@contoh.id "))
        assertEquals(AppResult.Err(AppError.SUDAH_TERDAFTAR), hasil)
    }

    @Test
    fun `kursus yang tidak ada mengembalikan TIDAK_DITEMUKAN`() = runTest {
        assertEquals(AppResult.Err(AppError.TIDAK_DITEMUKAN), daftar(valid.copy(kursusId = 999)))
    }
}
