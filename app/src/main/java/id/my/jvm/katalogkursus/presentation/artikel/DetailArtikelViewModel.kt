package id.my.jvm.katalogkursus.presentation.artikel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Artikel
import id.my.jvm.katalogkursus.domain.repository.ArtikelRepository
import id.my.jvm.katalogkursus.presentation.navigation.DetailArtikel
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.29
 */

sealed interface DetailArtikelUiState {
    data object Loading : DetailArtikelUiState
    data class Sukses(val artikel: Artikel) : DetailArtikelUiState
    data class Gagal(val error: AppError) : DetailArtikelUiState
}

@HiltViewModel
class DetailArtikelViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ArtikelRepository,
) : ViewModel() {

    private val artikelId = savedStateHandle.toRoute<DetailArtikel>().artikelId

    private val _uiState = MutableStateFlow<DetailArtikelUiState>(DetailArtikelUiState.Loading)
    val uiState: StateFlow<DetailArtikelUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    init {
        muat()
    }

    /** Dipanggil saat awal & dari tombol "Coba lagi". Job lama dibatalkan agar tidak ada request ganda. */
    fun muat() {
        job?.cancel()
        KatalogLog.mulai(FITUR, "Buka detail artikel id=$artikelId")
        job = viewModelScope.launch {
            _uiState.value = DetailArtikelUiState.Loading
            _uiState.value = when (val hasil = repository.detail(artikelId)) {
                is AppResult.Ok -> DetailArtikelUiState.Sukses(hasil.data)
                is AppResult.Err -> {
                    KatalogLog.gagal(FITUR, "Detail artikel id=$artikelId gagal: ${hasil.error}")
                    DetailArtikelUiState.Gagal(hasil.error)
                }
            }
        }
    }

    private companion object {
        const val FITUR = "Artikel"
    }
}
