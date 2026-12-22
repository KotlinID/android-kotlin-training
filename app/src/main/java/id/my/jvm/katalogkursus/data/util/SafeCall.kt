package id.my.jvm.katalogkursus.data.util

import id.my.jvm.katalogkursus.data.remote.NetworkJson
import id.my.jvm.katalogkursus.data.remote.dto.ErrorDto
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppException
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.util.KatalogLog
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.16
 */

/**
 * Menjalankan panggilan API dan mengubah exception teknis menjadi [AppResult] (slide 77).
 * CancellationException selalu diteruskan agar pembatalan coroutine tetap bekerja.
 */
suspend fun <T> safeCall(tag: String, block: suspend () -> T): AppResult<T> = try {
    AppResult.Ok(block())
} catch (e: CancellationException) {
    throw e // jangan telan pembatalan coroutine
} catch (e: Exception) {
    val error = e.toAppError()
    KatalogLog.gagal(tag, "Request gagal: $error", e)
    AppResult.Err(error, fields = (e as? HttpException)?.keErrorDto()?.fields.orEmpty())
}

/** Pemetaan exception → [AppError]. Urutan penting: SocketTimeoutException adalah turunan IOException. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is SocketTimeoutException -> AppError.TIMEOUT
    is IOException -> AppError.JARINGAN // UnknownHost, ConnectException, koneksi terputus
    is HttpException -> when (code()) {
        400, 422 -> AppError.DATA_TIDAK_VALID
        401 -> AppError.TIDAK_BERWENANG
        403 -> AppError.AKSES_DITOLAK
        404 -> AppError.TIDAK_DITEMUKAN
        409 -> AppError.SUDAH_TERDAFTAR
        in 500..599 -> AppError.SERVER
        else -> AppError.LAIN
    }
    is SerializationException -> AppError.PARSING
    else -> AppError.LAIN
}

/** Membaca body error dari server; null bila kosong atau formatnya tidak sesuai. */
fun HttpException.keErrorDto(): ErrorDto? =
    response()?.errorBody()?.string()?.takeIf { it.isNotBlank() }?.let {
        runCatching { NetworkJson.decodeFromString<ErrorDto>(it) }.getOrNull()
    }
