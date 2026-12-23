package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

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

/** Satu pintu akses data kursus. Domain mendefinisikan interface, data layer mengimplementasikannya. */
interface KursusRepository {
    fun observeAll(): Flow<List<Kursus>>

    fun observe(id: Int): Flow<Kursus?>

    fun observeFavorit(): Flow<Set<Int>>

    suspend fun toggleFavorit(id: Int)

    suspend fun daftar(pendaftaran: Pendaftaran): AppResult<Unit>

    /** Sesi 4: perbarui cache lokal dari server. [paksa] = abaikan TTL (pull-to-refresh). */
    suspend fun refresh(paksa: Boolean = false): AppResult<Unit> = AppResult.Ok(Unit)

    /** true selama sinkron berjalan. */
    val menyegarkan: StateFlow<Boolean> get() = MutableStateFlow(false)

    /** Waktu sinkron terakhir (epoch millis); null = belum pernah. */
    fun terakhirSinkron(): Flow<Long?> = flowOf(null)
}
