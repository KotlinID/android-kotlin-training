package id.my.jvm.katalogkursus.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.paging.ArtikelPagingSource
import id.my.jvm.katalogkursus.data.remote.paging.ArtikelPagingSource.Companion.PAGE_SIZE
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Artikel
import id.my.jvm.katalogkursus.domain.repository.ArtikelRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.22
 */

class ArtikelRepositoryImpl @Inject constructor(
    private val api: ArtikelApi,
) : ArtikelRepository {

    override fun daftar(query: String?): Flow<PagingData<Artikel>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE, // default 3×pageSize akan menggeser nomor halaman
            prefetchDistance = 3,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { ArtikelPagingSource(api, query) },
    ).flow

    override suspend fun detail(id: Int): AppResult<Artikel> =
        when (val hasil = safeCall(TAG) { api.detail(id) }) {
            is AppResult.Ok -> hasil.data.data?.let {
                KatalogLog.berhasil(TAG, "Detail artikel dimuat: id=${it.id} \"${it.judul}\"")
                AppResult.Ok(it.toDomain())
            } ?: AppResult.Err(AppError.TIDAK_DITEMUKAN)
            is AppResult.Err -> hasil
        }

    private companion object {
        const val TAG = "Artikel"
    }
}
