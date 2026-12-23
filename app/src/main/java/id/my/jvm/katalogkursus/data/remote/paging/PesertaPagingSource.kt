package id.my.jvm.katalogkursus.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.util.toAppError
import id.my.jvm.katalogkursus.domain.model.AppException
import id.my.jvm.katalogkursus.domain.model.Peserta
import id.my.jvm.katalogkursus.util.KatalogLog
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
 * Time: 10.53
 */

/**
 * Memuat peserta satu kursus per halaman (offset pagination, sama seperti [ArtikelPagingSource]).
 * [onTotal] menerima `meta.total` agar layar bisa menampilkan jumlah peserta sebenarnya.
 * Logcat hanya mencatat id kursus, halaman & jumlah item — nama/email peserta tidak pernah dicatat.
 */
class PesertaPagingSource(
    private val api: KursusApi,
    private val kursusId: Int,
    private val onTotal: (Int) -> Unit = {},
) : PagingSource<Int, Peserta>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Peserta> {
        val page = params.key ?: HALAMAN_PERTAMA
        return try {
            val respons = api.peserta(kursusId = kursusId, page = page, size = PAGE_SIZE)
            val totalPages = respons.meta?.totalPages ?: page
            val data = respons.data.orEmpty().map { it.toDomain() }
            respons.meta?.let { onTotal(it.total) }
            KatalogLog.berhasil(TAG, "Peserta kursus id=$kursusId halaman $page/$totalPages dimuat: ${data.size} item")
            LoadResult.Page(
                data = data,
                prevKey = if (page == HALAMAN_PERTAMA) null else page - 1,
                nextKey = if (page >= totalPages) null else page + 1,
            )
        } catch (e: IOException) {
            gagal(page, e)
        } catch (e: HttpException) {
            gagal(page, e)
        } catch (e: SerializationException) {
            gagal(page, e)
        }
    }

    private fun gagal(page: Int, e: Exception): LoadResult<Int, Peserta> {
        val error = e.toAppError()
        KatalogLog.gagal(TAG, "Gagal memuat peserta kursus id=$kursusId halaman $page: $error", e)
        return LoadResult.Error(AppException(error))
    }

    override fun getRefreshKey(state: PagingState<Int, Peserta>): Int? =
        state.anchorPosition?.let { posisi ->
            val halaman = state.closestPageToPosition(posisi)
            halaman?.prevKey?.plus(1) ?: halaman?.nextKey?.minus(1)
        }

    companion object {
        private const val TAG = "Peserta"
        const val HALAMAN_PERTAMA = 1
        const val PAGE_SIZE = 10
    }
}
