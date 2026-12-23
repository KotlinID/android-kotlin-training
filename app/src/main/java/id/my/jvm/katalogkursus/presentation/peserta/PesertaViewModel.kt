package id.my.jvm.katalogkursus.presentation.peserta

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.Peserta
import id.my.jvm.katalogkursus.domain.network.NetworkMonitor
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.repository.PesertaRepository
import id.my.jvm.katalogkursus.presentation.navigation.DaftarPeserta
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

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

@HiltViewModel
class PesertaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    kursusRepository: KursusRepository,
    pesertaRepository: PesertaRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val kursusId = savedStateHandle.toRoute<DaftarPeserta>().kursusId

    init {
        KatalogLog.mulai(FITUR, "Buka daftar peserta kursus id=$kursusId")
    }

    /** Judul kursus untuk subjudul TopAppBar (dari cache katalog, tanpa request tambahan). */
    val judulKursus: StateFlow<String?> = kursusRepository.observe(kursusId)
        .map { it?.judul }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _total = MutableStateFlow<Int?>(null)

    /** Jumlah peserta sebenarnya dari `meta.total` server; null = belum dimuat. */
    val total: StateFlow<Int?> = _total.asStateFlow()

    /** cachedIn: halaman yang sudah dimuat tetap ada saat rotasi. */
    val peserta: Flow<PagingData<Peserta>> = pesertaRepository
        .daftar(kursusId) { _total.value = it }
        .cachedIn(viewModelScope)

    val online: StateFlow<Boolean> = networkMonitor.online
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    private companion object {
        const val FITUR = "Peserta"
    }
}
