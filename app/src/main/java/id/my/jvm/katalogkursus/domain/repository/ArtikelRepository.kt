package id.my.jvm.katalogkursus.domain.repository

import androidx.paging.PagingData
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Artikel
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.20
 */

interface ArtikelRepository {
    /** Daftar artikel berhalaman; [query] null = semua artikel. */
    fun daftar(query: String?): Flow<PagingData<Artikel>>

    suspend fun detail(id: Int): AppResult<Artikel>
}
