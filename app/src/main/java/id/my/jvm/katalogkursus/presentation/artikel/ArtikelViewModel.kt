package id.my.jvm.katalogkursus.presentation.artikel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.Artikel
import id.my.jvm.katalogkursus.domain.network.NetworkMonitor
import id.my.jvm.katalogkursus.domain.repository.ArtikelRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.25
 */

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ArtikelViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    repository: ArtikelRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    /** Teks di kotak pencarian (langsung, tanpa jeda) — bertahan saat rotasi. */
    val query: StateFlow<String> = handle.getStateFlow(KEY_QUERY, "")

    /**
     * Pencarian (slide 72 & 93): request dikirim setelah pengguna berhenti mengetik 400 ms,
     * query sama tidak memicu request, dan flatMapLatest membatalkan Pager lama.
     * cachedIn menyimpan halaman agar tidak dimuat ulang saat rotasi.
     */
    val artikel: Flow<PagingData<Artikel>> = query
        .debounce(DEBOUNCE_MS)
        .map { it.trim() }
        .distinctUntilChanged()
        .onEach { q -> KatalogLog.mulai("Artikel", if (q.isEmpty()) "Tampilkan daftar artikel" else "Cari artikel q=\"$q\"") }
        .flatMapLatest { q -> repository.daftar(q.ifBlank { null }) }
        .cachedIn(viewModelScope)

    val online: StateFlow<Boolean> = networkMonitor.online
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun onQuery(query: String) {
        handle[KEY_QUERY] = query
    }

    companion object {
        internal const val KEY_QUERY = "queryArtikel"
        internal const val DEBOUNCE_MS = 400L
    }
}
