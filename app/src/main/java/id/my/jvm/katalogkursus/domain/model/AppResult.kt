package id.my.jvm.katalogkursus.domain.model

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.10
 */

/** Hasil eksplisit dari data layer: sukses atau gagal, bukan exception yang dilempar ke UI. */
sealed interface AppResult<out T> {
    data class Ok<T>(val data: T) : AppResult<T>
    data class Err(val error: AppError) : AppResult<Nothing>
}

enum class AppError { JARINGAN, TIDAK_DITEMUKAN, SUDAH_TERDAFTAR, DATA_TIDAK_VALID, LAIN }
