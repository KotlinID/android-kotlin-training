package id.my.jvm.katalogkursus.presentation.grup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.data.repository.GrupRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Grup
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.repository.GrupRepository
import id.my.jvm.katalogkursus.presentation.navigation.DetailGrup
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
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
 * Time: 07.10
 */
@HiltViewModel
class GrupViewModel @Inject constructor(
    private val repo: GrupRepository,
) : ViewModel() {

    val grup: StateFlow<List<Grup>?> = repo.ringkasan()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Pesan error di dialog tambah grup; null = tidak ada error. */
    private val _errorTambah = MutableStateFlow<String?>(null)
    val errorTambah: StateFlow<String?> = _errorTambah.asStateFlow()

    fun tambah(nama: String, berhasil: () -> Unit) {
        viewModelScope.launch {
            when (val hasil = repo.tambah(nama)) {
                is AppResult.Ok -> {
                    _errorTambah.value = null
                    berhasil()
                }
                is AppResult.Err -> _errorTambah.value = hasil.fields[GrupRepositoryImpl.FIELD_NAMA]
            }
        }
    }

    fun resetError() {
        _errorTambah.value = null
    }

    fun hapus(grup: Grup) {
        viewModelScope.launch { repo.hapus(grup.id) }
    }
}

data class DetailGrupUiState(val memuat: Boolean = true, val grup: Grup? = null, val anggota: List<Kontak> = emptyList())

@HiltViewModel
class DetailGrupViewModel @Inject constructor(
    handle: SavedStateHandle,
    repo: GrupRepository,
) : ViewModel() {
    private val id = handle.toRoute<DetailGrup>().grupId

    val uiState: StateFlow<DetailGrupUiState> = repo.anggota(id)
        .map { DetailGrupUiState(memuat = false, grup = it?.first, anggota = it?.second.orEmpty()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailGrupUiState())
}
