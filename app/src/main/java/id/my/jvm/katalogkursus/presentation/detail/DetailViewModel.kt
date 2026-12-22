package id.my.jvm.katalogkursus.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.presentation.navigation.Detail
import id.my.jvm.katalogkursus.util.KatalogLog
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
 * Time: 06.13
 */

/** Status layar Detail saling eksklusif → sealed interface. */
sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Sukses(val kursus: Kursus, val favorit: Boolean) : DetailUiState
    data object TidakDitemukan : DetailUiState
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: KursusRepository,
) : ViewModel() {

    // Argumen navigasi dibaca dari SavedStateHandle: yang dikirim hanya id, data diambil dari repository.
    private val kursusId = savedStateHandle.toRoute<Detail>().kursusId
    private var detailTercatat = false

    init {
        KatalogLog.mulai(FITUR, "Buka detail kursus id=$kursusId")
    }

    val uiState: StateFlow<DetailUiState> =
        combine(repository.observe(kursusId), repository.observeFavorit()) { kursus, favorit ->
            if (kursus != null && !detailTercatat) {
                detailTercatat = true
                KatalogLog.berhasil(FITUR, "Detail kursus tampil: id=${kursus.id} \"${kursus.judul}\"")
            }
            if (kursus == null) DetailUiState.TidakDitemukan else DetailUiState.Sukses(kursus, kursus.id in favorit)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    fun onToggleFavorit() {
        viewModelScope.launch { repository.toggleFavorit(kursusId) }
    }

    private companion object {
        const val FITUR = "Kursus"
    }
}
