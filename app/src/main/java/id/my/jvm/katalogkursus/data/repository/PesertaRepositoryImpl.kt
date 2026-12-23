package id.my.jvm.katalogkursus.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.paging.PesertaPagingSource
import id.my.jvm.katalogkursus.data.remote.paging.PesertaPagingSource.Companion.PAGE_SIZE
import id.my.jvm.katalogkursus.domain.model.Peserta
import id.my.jvm.katalogkursus.domain.repository.PesertaRepository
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
 * Time: 10.53
 */

class PesertaRepositoryImpl @Inject constructor(
    private val api: KursusApi,
) : PesertaRepository {

    override fun daftar(kursusId: Int, onTotal: (Int) -> Unit): Flow<PagingData<Peserta>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE, // default 3×pageSize akan menggeser nomor halaman
            prefetchDistance = 3,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { PesertaPagingSource(api, kursusId, onTotal) },
    ).flow
}
