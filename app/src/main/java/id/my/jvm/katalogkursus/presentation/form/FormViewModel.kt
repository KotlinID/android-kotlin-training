package id.my.jvm.katalogkursus.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.usecase.DaftarKursusUseCase
import id.my.jvm.katalogkursus.domain.validation.ValidasiPendaftaran
import id.my.jvm.katalogkursus.presentation.navigation.FormPendaftaran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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
@HiltViewModel
class FormViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    repository: KursusRepository,
    private val daftarKursus: DaftarKursusUseCase,
) : ViewModel() {

    private val kursusId = handle.toRoute<FormPendaftaran>().kursusId

    // Isian form disimpan di SavedStateHandle agar tidak hilang saat rotasi / process death.
    private val nama = handle.getStateFlow(KEY_NAMA, "")
    private val email = handle.getStateFlow(KEY_EMAIL, "")
    private val level = handle.getStateFlow(KEY_LEVEL, "")
    private val setuju = handle.getStateFlow(KEY_SETUJU, false)

    private data class Status(val mengirim: Boolean = false, val terdaftar: Boolean = false, val pesanError: Int? = null)

    private val status = MutableStateFlow(Status())

    val uiState: StateFlow<FormUiState> =
        combine(repository.observe(kursusId), nama, email, level, setuju) { kursus, n, e, l, s ->
            FormUiState(kursus = kursus, nama = n, email = e, level = l, setuju = s)
        }.combine(status) { form, st ->
            form.copy(mengirim = st.mengirim, terdaftar = st.terdaftar, pesanError = st.pesanError)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FormUiState())

    fun onNama(value: String) {
        handle[KEY_NAMA] = value
    }

    fun onEmail(value: String) {
        handle[KEY_EMAIL] = value.trim()
    }

    fun onLevel(value: String) {
        handle[KEY_LEVEL] = value
    }

    fun onSetuju(value: Boolean) {
        handle[KEY_SETUJU] = value
    }

    fun daftar() {
        if (status.value.mengirim) return
        val pendaftaran = Pendaftaran(kursusId = kursusId, nama = nama.value, email = email.value, level = level.value)
        if (!ValidasiPendaftaran.valid(pendaftaran) || !setuju.value) return

        viewModelScope.launch {
            status.update { it.copy(mengirim = true, pesanError = null) }
            val hasil = daftarKursus(pendaftaran)
            status.update {
                when (hasil) {
                    is AppResult.Ok -> it.copy(mengirim = false, terdaftar = true)
                    is AppResult.Err -> it.copy(mengirim = false, pesanError = hasil.error.toPesan())
                }
            }
        }
    }

    /** Dipanggil UI setelah event sukses ditangani (navigasi + Snackbar), agar tidak terulang. */
    fun onTerdaftarDitangani() {
        status.update { it.copy(terdaftar = false) }
    }

    fun onErrorDitampilkan() {
        status.update { it.copy(pesanError = null) }
    }

    private fun AppError.toPesan(): Int = when (this) {
        AppError.SUDAH_TERDAFTAR -> R.string.error_sudah_terdaftar
        AppError.JARINGAN -> R.string.error_jaringan
        else -> R.string.error_umum
    }

    companion object {
        internal const val KEY_NAMA = "nama"
        internal const val KEY_EMAIL = "email"
        internal const val KEY_LEVEL = "level"
        internal const val KEY_SETUJU = "setuju"
    }
}
