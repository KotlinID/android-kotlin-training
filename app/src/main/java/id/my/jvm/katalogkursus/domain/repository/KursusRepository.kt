package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import kotlinx.coroutines.flow.Flow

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
}
