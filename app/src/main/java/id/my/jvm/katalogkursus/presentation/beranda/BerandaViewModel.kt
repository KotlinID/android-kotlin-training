package id.my.jvm.katalogkursus.presentation.beranda

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.FilterKursus
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Urutan
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.usecase.GetKursusAktifUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.11
 */
@HiltViewModel
class BerandaViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    private val repository: KursusRepository,
    getKursusAktif: GetKursusAktifUseCase,
) : ViewModel() {

    // Input pengguna disimpan di SavedStateHandle agar bertahan saat rotasi & process death.
    private val kategori = handle.getStateFlow(KEY_KATEGORI, Kursus.SEMUA)
    private val query = handle.getStateFlow(KEY_QUERY, "")
    private val cariAktif = handle.getStateFlow(KEY_CARI_AKTIF, false)
    private val urutan = handle.getStateFlow(KEY_URUTAN, Urutan.JUDUL.name)
    private val terpilihId = handle.getStateFlow<Int?>(KEY_TERPILIH, null)

    private val filter = combine(kategori, query, urutan) { k, q, u -> FilterKursus(k, q, Urutan.valueOf(u)) }

    val uiState: StateFlow<BerandaUiState> =
        combine(getKursusAktif(filter), repository.observeFavorit(), filter, cariAktif, terpilihId) { kursus, favorit, f, cari, terpilih ->
            BerandaUiState(
                kursus = kursus,
                favorit = favorit,
                kategori = f.kategori,
                query = f.query,
                cariAktif = cari,
                urutan = f.urutan,
                terpilihId = terpilih,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BerandaUiState(isLoading = true),
        )

    fun onKategori(kategori: String) {
        handle[KEY_KATEGORI] = kategori
    }

    fun onQueryChange(query: String) {
        handle[KEY_QUERY] = query
    }

    fun onToggleCari() {
        val aktif = !cariAktif.value
        handle[KEY_CARI_AKTIF] = aktif
        if (!aktif) handle[KEY_QUERY] = ""
    }

    fun onUrutan(urutan: Urutan) {
        handle[KEY_URUTAN] = urutan.name
    }

    fun onPilih(kursusId: Int?) {
        handle[KEY_TERPILIH] = kursusId
    }

    fun onToggleFavorit(kursusId: Int) {
        viewModelScope.launch { repository.toggleFavorit(kursusId) }
    }

    companion object {
        internal const val KEY_KATEGORI = "kategori"
        internal const val KEY_QUERY = "query"
        internal const val KEY_CARI_AKTIF = "cariAktif"
        internal const val KEY_URUTAN = "urutan"
        internal const val KEY_TERPILIH = "terpilihId"
    }
}
