package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Profil
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.17
 */

/** Autentikasi & sesi. ViewModel hanya mengenal interface ini, bukan Retrofit, token, atau DTO. */
interface AuthRepository {
    /** true selama ada token tersimpan. */
    val sudahLogin: Flow<Boolean>

    /** Memancarkan nilai saat refresh token gagal dan pengguna harus login ulang. */
    val sesiBerakhir: Flow<Unit>

    /** Status login saat ini — untuk memilih start destination. */
    fun sudahLoginSekarang(): Boolean

    suspend fun login(email: String, password: String): AppResult<Unit>

    /** Selalu berhasil di sisi aplikasi walau request ke server gagal (slide 54). */
    suspend fun logout()

    suspend fun profil(): AppResult<Profil>
}
