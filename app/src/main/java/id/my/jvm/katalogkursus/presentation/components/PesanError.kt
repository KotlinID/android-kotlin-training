package id.my.jvm.katalogkursus.presentation.components

import androidx.annotation.StringRes
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppException

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.18
 */

/** Pesan ramah pengguna untuk setiap [AppError] (slide 83). Detail teknis cukup di Logcat. */
@StringRes
fun AppError.pesanRes(): Int = when (this) {
    AppError.JARINGAN -> R.string.error_jaringan
    AppError.TIMEOUT -> R.string.error_timeout
    AppError.TIDAK_BERWENANG -> R.string.error_tidak_berwenang
    AppError.AKSES_DITOLAK -> R.string.error_akses_ditolak
    AppError.TIDAK_DITEMUKAN -> R.string.error_tidak_ditemukan
    AppError.SUDAH_TERDAFTAR -> R.string.error_sudah_terdaftar
    AppError.DATA_TIDAK_VALID -> R.string.error_data_tidak_valid
    AppError.SERVER -> R.string.error_server
    AppError.PARSING -> R.string.error_parsing
    AppError.LAIN -> R.string.error_umum
}

/** Error dari `LoadState.Error` Paging 3 → [AppError]. */
fun Throwable.keAppError(): AppError = (this as? AppException)?.error ?: AppError.LAIN
