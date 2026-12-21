package id.my.jvm.katalogkursus.domain.usecase

import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.validation.ValidasiPendaftaran
import javax.inject.Inject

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

/** Satu aksi bisnis: mendaftarkan peserta ke kursus setelah datanya divalidasi. */
class DaftarKursusUseCase @Inject constructor(
    private val repository: KursusRepository,
) {
    suspend operator fun invoke(pendaftaran: Pendaftaran): AppResult<Unit> {
        val bersih = pendaftaran.copy(nama = pendaftaran.nama.trim(), email = pendaftaran.email.trim())
        if (!ValidasiPendaftaran.valid(bersih)) return AppResult.Err(AppError.DATA_TIDAK_VALID)
        return repository.daftar(bersih)
    }
}
