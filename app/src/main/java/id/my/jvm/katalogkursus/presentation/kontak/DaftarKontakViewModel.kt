package id.my.jvm.katalogkursus.presentation.kontak

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.domain.repository.KontakRepository
import id.my.jvm.katalogkursus.domain.repository.SettingRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.54
 */
data class DaftarKontakUiState(
    val memuat: Boolean = true,
    val kontak: List<Kontak> = emptyList(),
    val query: String = "",
    val hanyaFavorit: Boolean = false,
    val urutan: UrutanKontak = UrutanKontak.NAMA,
)

sealed interface KontakEvent {
    /** Snackbar "Kontak dihapus" dengan aksi Batal (slide 93). */
    data class Dihapus(val kontak: Kontak) : KontakEvent
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class DaftarKontakViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    private val repo: KontakRepository,
    private val setting: SettingRepository,
) : ViewModel() {

    private val query = handle.getStateFlow(KEY_QUERY, "")
    private val hanyaFavorit = handle.getStateFlow(KEY_FAVORIT, false)
    private val urutan: Flow<UrutanKontak> = setting.pengaturan.map { it.urutanKontak }.distinctUntilChanged()

    private val _event = Channel<KontakEvent>(Channel.BUFFERED)
    val event: Flow<KontakEvent> = _event.receiveAsFlow()

    /**
     * Query baru dikirim ke Room setelah pengguna berhenti mengetik 300 ms. flatMapLatest membatalkan
     * Flow query lama, sehingga hasil pencarian lama tidak pernah menimpa yang baru.
     */
    private val hasil: Flow<List<Kontak>> =
        combine(query.debounce(300).distinctUntilChanged(), hanyaFavorit, urutan, ::Triple)
            .flatMapLatest { (q, fav, urut) -> repo.daftar(q, fav, urut) }

    val uiState: StateFlow<DaftarKontakUiState> =
        combine(hasil, query, hanyaFavorit, urutan) { list, q, fav, urut ->
            DaftarKontakUiState(memuat = false, kontak = list, query = q, hanyaFavorit = fav, urutan = urut)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DaftarKontakUiState())

    fun onQuery(value: String) {
        handle[KEY_QUERY] = value
    }

    fun onHanyaFavorit(value: Boolean) {
        handle[KEY_FAVORIT] = value
    }

    /** Urutan disimpan di DataStore sehingga tetap sama setelah aplikasi ditutup (slide 95). */
    fun onUrutan(value: UrutanKontak) {
        viewModelScope.launch { setting.setUrutanKontak(value) }
    }

    fun onFavorit(kontak: Kontak) {
        viewModelScope.launch { repo.setFavorit(kontak.id, !kontak.favorit) }
    }

    fun hapus(kontak: Kontak) {
        viewModelScope.launch {
            repo.hapus(kontak)
            _event.send(KontakEvent.Dihapus(kontak))
        }
    }

    /** Undo: simpan ulang baris yang sama (id & waktu dibuat dipertahankan). */
    fun batalHapus(kontak: Kontak) {
        viewModelScope.launch {
            repo.simpan(kontak)
            KatalogLog.info(KONTAK, "Hapus dibatalkan: id=${kontak.id}")
        }
    }

    private companion object {
        private const val KONTAK = "Kontak"
        private const val KEY_QUERY = "query"
        private const val KEY_FAVORIT = "hanya_favorit"
    }
}
