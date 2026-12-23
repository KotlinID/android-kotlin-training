package id.my.jvm.katalogkursus.presentation.kontak

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.repository.GrupRepository
import id.my.jvm.katalogkursus.domain.repository.KontakRepository
import id.my.jvm.katalogkursus.presentation.navigation.DetailKontak
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
sealed interface DetailKontakUiState {
    data object Memuat : DetailKontakUiState
    data object TidakAda : DetailKontakUiState
    data class Ada(val kontak: Kontak, val namaGrup: String? = null) : DetailKontakUiState
}

@HiltViewModel
class DetailKontakViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repo: KontakRepository,
    grupRepo: GrupRepository,
) : ViewModel() {

    private val id = handle.toRoute<DetailKontak>().kontakId

    /** Flow dari Room: setelah diedit, Detail otomatis menampilkan data terbaru. */
    val uiState: StateFlow<DetailKontakUiState> = combine(repo.observe(id), grupRepo.ringkasan()) { k, grup ->
        if (k == null) {
            DetailKontakUiState.TidakAda
        } else {
            DetailKontakUiState.Ada(k, namaGrup = grup.firstOrNull { it.id == k.grupId }?.nama)
        }
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailKontakUiState.Memuat)

    fun onFavorit(kontak: Kontak) {
        viewModelScope.launch { repo.setFavorit(kontak.id, !kontak.favorit) }
    }

    fun hapus(kontak: Kontak, selesai: () -> Unit) {
        viewModelScope.launch {
            repo.hapus(kontak)
            selesai()
        }
    }
}
