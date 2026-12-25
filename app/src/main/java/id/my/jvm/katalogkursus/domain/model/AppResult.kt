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

    /** [fields]: pesan validasi per field dari server (HTTP 422), mis. `"email" -> "Email belum terdaftar"`. */
    data class Err(val error: AppError, val fields: Map<String, String> = emptyMap()) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Ok -> AppResult.Ok(transform(data))
    is AppResult.Err -> this
}

/**
 * Error yang dimengerti aplikasi. Exception teknis (IOException, HttpException, SerializationException)
 * dipetakan ke sini di data layer, sehingga ViewModel & UI tidak mengenal Retrofit/OkHttp.
 */
enum class AppError {
    JARINGAN,
    TIMEOUT,

    /** HTTP 401: belum login / sesi berakhir. */
    TIDAK_BERWENANG,

    /** HTTP 403. */
    AKSES_DITOLAK,
    TIDAK_DITEMUKAN,
    SUDAH_TERDAFTAR,

    /** HTTP 400/422 atau validasi klien. */
    DATA_TIDAK_VALID,

    /** HTTP 5xx. */
    SERVER,

    /** Format JSON tidak sesuai DTO. */
    PARSING,
    LAIN,
}

/** Membawa [AppError] lewat jalur yang hanya mengenal Throwable, mis. `LoadState.Error` milik Paging 3. */
class AppException(val error: AppError) : Exception(error.name)
