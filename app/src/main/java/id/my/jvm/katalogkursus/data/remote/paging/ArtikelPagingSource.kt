package id.my.jvm.katalogkursus.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.util.toAppError
import id.my.jvm.katalogkursus.domain.model.AppException
import id.my.jvm.katalogkursus.domain.model.Artikel
import java.io.IOException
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
 * Time: 03.21
 */

/**
 * Memuat satu halaman artikel berdasarkan nomor halaman (offset pagination, slide 91).
 * Error dikembalikan sebagai LoadResult.Error berisi [AppException] → ditampilkan lewat LoadState.
 */
class ArtikelPagingSource(
    private val api: ArtikelApi,
    private val query: String?,
) : PagingSource<Int, Artikel>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Artikel> {
        val page = params.key ?: HALAMAN_PERTAMA
        return try {
            // Ukuran tetap PAGE_SIZE (bukan params.loadSize) agar nomor halaman tidak bergeser.
            val respons = api.daftar(page = page, size = PAGE_SIZE, q = query)
            val totalPages = respons.meta?.totalPages ?: page
            LoadResult.Page(
                data = respons.data.orEmpty().map { it.toDomain() },
                prevKey = if (page == HALAMAN_PERTAMA) null else page - 1,
                nextKey = if (page >= totalPages) null else page + 1,
            )
        } catch (e: IOException) {
            LoadResult.Error(AppException(e.toAppError()))
        } catch (e: HttpException) {
            LoadResult.Error(AppException(e.toAppError()))
        } catch (e: SerializationException) {
            LoadResult.Error(AppException(e.toAppError()))
        }
    }

    /** Halaman yang dimuat ulang saat refresh: halaman terdekat dengan posisi scroll terakhir. */
    override fun getRefreshKey(state: PagingState<Int, Artikel>): Int? =
        state.anchorPosition?.let { posisi ->
            val halaman = state.closestPageToPosition(posisi)
            halaman?.prevKey?.plus(1) ?: halaman?.nextKey?.minus(1)
        }

    companion object {
        const val HALAMAN_PERTAMA = 1
        const val PAGE_SIZE = 10
    }
}
