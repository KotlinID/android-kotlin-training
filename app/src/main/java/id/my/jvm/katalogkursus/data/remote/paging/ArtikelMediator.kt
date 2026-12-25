package id.my.jvm.katalogkursus.data.remote.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import id.my.jvm.katalogkursus.data.local.AppDatabase
import id.my.jvm.katalogkursus.data.local.entity.ArtikelEntity
import id.my.jvm.katalogkursus.data.local.entity.RemoteKey
import id.my.jvm.katalogkursus.data.local.entity.SinkronMeta
import id.my.jvm.katalogkursus.data.local.mapper.toEntity
import id.my.jvm.katalogkursus.data.remote.api.ArtikelApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.util.toAppError
import id.my.jvm.katalogkursus.domain.model.AppException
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
 * Time: 07.26
 */
/**
 * Paging 3 + Room + API (slide 74–75). Paging selalu membaca dari Room; mediator hanya mengisi Room
 * dari server saat daftar butuh halaman baru. Hasilnya daftar artikel tetap bisa di-scroll saat offline.
 */
@OptIn(ExperimentalPagingApi::class)
class ArtikelMediator(
    private val api: ArtikelApi,
    private val db: AppDatabase,
    private val sekarang: () -> Long = System::currentTimeMillis,
) : RemoteMediator<Int, ArtikelEntity>() {

    /** Cache masih segar → tampilkan dari Room tanpa refresh awal (hemat kuota & baterai). */
    override suspend fun initialize(): InitializeAction {
        val terakhir = db.sinkronMetaDao().waktu(KUNCI)
        val segar = terakhir != null && sekarang() - terakhir < TTL_MS && db.artikelDao().jumlah() > 0
        return if (segar) {
            KatalogLog.info(TAG, "Daftar artikel dari cache Room (tanpa refresh awal)")
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(loadType: LoadType, state: PagingState<Int, ArtikelEntity>): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> ArtikelPagingSource.HALAMAN_PERTAMA

            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)

            LoadType.APPEND -> db.remoteKeyDao().get(LABEL)?.nextPage
                ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
        return try {
            val size = ArtikelPagingSource.PAGE_SIZE
            val respons = api.daftar(page = page, size = size)
            val data = respons.data.orEmpty()
            val totalPages = respons.meta?.totalPages ?: page
            val habis = data.isEmpty() || page >= totalPages
            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.artikelDao().hapusSemua()
                    db.remoteKeyDao().hapus(LABEL)
                    db.sinkronMetaDao().simpan(SinkronMeta(KUNCI, sekarang()))
                }
                db.remoteKeyDao().simpan(RemoteKey(LABEL, if (habis) null else page + 1))
                db.artikelDao().insertSemua(
                    data.mapIndexed { i, dto -> dto.toDomain().toEntity(urutan = (page - 1) * size + i) },
                )
            }
            KatalogLog.berhasil(TAG, "Halaman $page/$totalPages disimpan ke Room: ${data.size} artikel ($loadType)")
            MediatorResult.Success(endOfPaginationReached = habis)
        } catch (e: IOException) {
            gagal(page, e)
        } catch (e: HttpException) {
            gagal(page, e)
        } catch (e: SerializationException) {
            gagal(page, e)
        }
    }

    private fun gagal(page: Int, e: Exception): MediatorResult {
        val error = e.toAppError()
        KatalogLog.gagal(TAG, "Mediator gagal memuat halaman $page: $error (data Room tetap tampil)", e)
        return MediatorResult.Error(AppException(error))
    }

    companion object {
        private const val TAG = "Artikel"
        const val LABEL = "artikel"
        const val KUNCI = "artikel"
        const val TTL_MS = 15 * 60 * 1000L
    }
}
