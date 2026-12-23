package id.my.jvm.katalogkursus.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import id.my.jvm.katalogkursus.data.local.AppDatabase
import id.my.jvm.katalogkursus.data.local.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.paging.ArtikelMediator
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
import kotlinx.coroutines.flow.map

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

/**
 * Sesi 4: daftar artikel tanpa pencarian memakai RemoteMediator + Room (offline, slide 74–75).
 * Pencarian tetap network-only lewat ArtikelPagingSource Sesi 3: hasil pencarian tidak di-cache
 * karena kombinasinya tak terbatas dan cepat basi (slide 66: network-only).
 */
@OptIn(ExperimentalPagingApi::class)
class ArtikelRepositoryImpl @Inject constructor(
    private val api: ArtikelApi,
    private val db: AppDatabase,
) : ArtikelRepository {

    private val config = PagingConfig(
        pageSize = PAGE_SIZE,
        initialLoadSize = PAGE_SIZE, // default 3×pageSize akan menggeser nomor halaman
        prefetchDistance = 3,
        enablePlaceholders = false,
    )

    override fun daftar(query: String?): Flow<PagingData<Artikel>> =
        if (query == null) {
            Pager(
                config = config,
                remoteMediator = ArtikelMediator(api, db),
                pagingSourceFactory = { db.artikelDao().pagingSource() },
            ).flow.map { data -> data.map { it.toDomain() } }
        } else {
            Pager(config = config, pagingSourceFactory = { ArtikelPagingSource(api, query) }).flow
        }

    /** Network-first (slide 66): ambil terbaru dari API; gagal (mis. offline) → pakai salinan di Room. */
    override suspend fun detail(id: Int): AppResult<Artikel> {
        val hasil = safeCall(TAG) { api.detail(id) }
        if (hasil is AppResult.Ok) {
            val artikel = hasil.data.data ?: return AppResult.Err(AppError.TIDAK_DITEMUKAN)
            db.artikelDao().perbaruiIsi(artikel.id, artikel.isi)
            KatalogLog.berhasil(TAG, "Detail artikel dimuat: id=${artikel.id} \"${artikel.judul}\"")
            return AppResult.Ok(artikel.toDomain())
        }
        val lokal = db.artikelDao().byId(id)
        return if (lokal != null) {
            KatalogLog.info(TAG, "Detail artikel id=$id dari cache Room (offline)")
            AppResult.Ok(lokal.toDomain())
        } else {
            hasil as AppResult.Err
        }
    }

    private companion object {
        const val TAG = "Artikel"
    }
}
