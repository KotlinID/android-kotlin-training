package id.my.jvm.katalogkursus.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.Event
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.usecase.DaftarKursusUseCase
import id.my.jvm.katalogkursus.domain.validation.ValidasiPendaftaran
import id.my.jvm.katalogkursus.presentation.components.pesanRes
import id.my.jvm.katalogkursus.presentation.navigation.FormPendaftaran
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val kursusId = handle.toRoute<FormPendaftaran>().kursusId

    // Isian form disimpan di SavedStateHandle agar tidak hilang saat rotasi / process death.
    private val nama = handle.getStateFlow(KEY_NAMA, "")
    private val email = handle.getStateFlow(KEY_EMAIL, "")
    private val level = handle.getStateFlow(KEY_LEVEL, "")
    private val setuju = handle.getStateFlow(KEY_SETUJU, false)

    private data class Status(val mengirim: Boolean = false, val terdaftar: Boolean = false, val pesanError: Int? = null)

    private val status = MutableStateFlow(Status())

    init {
        KatalogLog.mulai(FITUR, "Buka form pendaftaran kursus id=$kursusId")
    }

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
        if (!ValidasiPendaftaran.valid(pendaftaran) || !setuju.value) {
            KatalogLog.info(FITUR, "Form pendaftaran belum valid, request tidak dikirim")
            return
        }
        // Nama & email tidak dicatat: data pribadi tidak boleh masuk Logcat.
        KatalogLog.mulai(FITUR, "Kirim pendaftaran kursus id=$kursusId, level=${pendaftaran.level}")

        viewModelScope.launch {
            status.update { it.copy(mengirim = true, pesanError = null) }
            val hasil = daftarKursus(pendaftaran)
            when (hasil) {
                is AppResult.Ok -> {
                    KatalogLog.berhasil(FITUR, "Pendaftaran kursus id=$kursusId berhasil (201)")
                    // Sesi 5: hanya id & level, tanpa nama/email (slide 53).
                    analytics.event(Event.DAFTAR_KURSUS, mapOf("kursus_id" to kursusId, "level" to pendaftaran.level))
                }

                is AppResult.Err -> KatalogLog.gagal(FITUR, "Pendaftaran kursus id=$kursusId ditolak: ${hasil.error}")
            }
            status.update {
                when (hasil) {
                    is AppResult.Ok -> it.copy(mengirim = false, terdaftar = true)
                    is AppResult.Err -> it.copy(mengirim = false, pesanError = hasil.error.pesanRes())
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

    companion object {
        private const val FITUR = "Kursus"
        internal const val KEY_NAMA = "nama"
        internal const val KEY_EMAIL = "email"
        internal const val KEY_LEVEL = "level"
        internal const val KEY_SETUJU = "setuju"
    }
}
