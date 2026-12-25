package id.my.jvm.katalogkursus.presentation.kontak

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.data.repository.KontakRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Grup
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.repository.GrupRepository
import id.my.jvm.katalogkursus.domain.repository.KontakRepository
import id.my.jvm.katalogkursus.domain.validation.ValidasiKontak
import id.my.jvm.katalogkursus.presentation.navigation.FormKontak
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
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
 * Date: 23/12/26
 * Time: 06.54
 */
/** State form (slide 94). Error null = belum dicek / valid. */
data class FormKontakUiState(
    val modeEdit: Boolean = false,
    val nama: String = "",
    val telepon: String = "",
    val email: String = "",
    val alamat: String = "",
    val grupId: Long? = null,
    val daftarGrup: List<Grup> = emptyList(),
    val errNama: Boolean = false,
    val errTelepon: String? = null,
    val errEmail: Boolean = false,
    val menyimpan: Boolean = false,
    val tersimpan: Boolean = false,
)

@HiltViewModel
class FormKontakViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    private val repo: KontakRepository,
    grupRepo: GrupRepository,
) : ViewModel() {

    private val kontakId: Long? = handle.toRoute<FormKontak>().kontakId

    // Isian disimpan di SavedStateHandle → bertahan saat rotasi & process death (slide 98).
    private val nama = handle.getStateFlow(KEY_NAMA, "")
    private val telepon = handle.getStateFlow(KEY_TELEPON, "")
    private val email = handle.getStateFlow(KEY_EMAIL, "")
    private val alamat = handle.getStateFlow(KEY_ALAMAT, "")
    private val grupId = handle.getStateFlow<Long?>(KEY_GRUP, null)
    private val daftarGrup = grupRepo.ringkasan()

    private data class Status(
        val dicek: Boolean = false,
        val errTeleponServer: String? = null,
        val menyimpan: Boolean = false,
        val tersimpan: Boolean = false,
    )

    private val status = MutableStateFlow(Status())

    /** Kontak asli saat mode edit: favorit, foto & waktu dibuat dipertahankan. */
    private var asli: Kontak? = null

    init {
        if (kontakId != null && handle.get<Boolean>(KEY_TERMUAT) != true) {
            viewModelScope.launch {
                repo.observe(kontakId).first()?.let { k ->
                    asli = k
                    handle[KEY_NAMA] = k.nama
                    handle[KEY_TELEPON] = k.telepon
                    handle[KEY_EMAIL] = k.email.orEmpty()
                    handle[KEY_ALAMAT] = k.alamat.orEmpty()
                    handle[KEY_GRUP] = k.grupId
                    handle[KEY_TERMUAT] = true
                }
            }
        } else if (kontakId != null) {
            viewModelScope.launch { asli = repo.observe(kontakId).first() }
        }
    }

    val uiState: StateFlow<FormKontakUiState> =
        combine(
            combine(nama, telepon, email, alamat, ::IsianTeks),
            grupId,
            daftarGrup,
            status,
        ) { (n, t, e, a), g, semuaGrup, s ->
            FormKontakUiState(
                grupId = g.takeIf { id -> semuaGrup.any { it.id == id } },
                daftarGrup = semuaGrup,
                modeEdit = kontakId != null,
                nama = n,
                telepon = t,
                email = e,
                alamat = a,
                errNama = s.dicek && !ValidasiKontak.namaValid(n),
                errTelepon = when {
                    s.dicek && !ValidasiKontak.teleponValid(t) -> ERR_FORMAT
                    else -> s.errTeleponServer
                },
                errEmail = s.dicek && !ValidasiKontak.emailValid(e),
                menyimpan = s.menyimpan,
                tersimpan = s.tersimpan,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FormKontakUiState(modeEdit = kontakId != null))

    fun onNama(value: String) {
        handle[KEY_NAMA] = value
    }

    fun onTelepon(value: String) {
        handle[KEY_TELEPON] = value
        status.update { it.copy(errTeleponServer = null) }
    }

    fun onEmail(value: String) {
        handle[KEY_EMAIL] = value.trim()
    }

    fun onAlamat(value: String) {
        handle[KEY_ALAMAT] = value
    }

    fun onGrup(id: Long?) {
        handle[KEY_GRUP] = id
    }

    fun simpan() {
        if (status.value.menyimpan) return
        status.update { it.copy(dicek = true) }
        val n = nama.value
        val t = telepon.value
        val e = email.value
        if (!ValidasiKontak.namaValid(n) || !ValidasiKontak.teleponValid(t) || !ValidasiKontak.emailValid(e)) return
        // Mode edit tapi data lama belum termuat: jangan sampai tersimpan sebagai kontak baru.
        if (kontakId != null && asli == null) return

        viewModelScope.launch {
            status.update { it.copy(menyimpan = true) }
            val dasar = asli ?: Kontak(nama = n, telepon = t)
            val kontak = dasar.copy(
                nama = n,
                telepon = ValidasiKontak.normalisasiTelepon(t),
                email = e,
                alamat = alamat.value,
                grupId = grupId.value,
            )
            when (val hasil = repo.simpan(kontak)) {
                is AppResult.Ok -> status.update { it.copy(menyimpan = false, tersimpan = true) }

                is AppResult.Err -> status.update {
                    it.copy(menyimpan = false, errTeleponServer = hasil.fields[KontakRepositoryImpl.FIELD_TELEPON])
                }
            }
        }
    }

    companion object {
        /** Penanda error format; teks error dari repository (mis. nomor ganda) ditampilkan apa adanya. */
        const val ERR_FORMAT = "format"
        private const val KEY_NAMA = "nama"
        private const val KEY_TELEPON = "telepon"
        private const val KEY_EMAIL = "email"
        private const val KEY_ALAMAT = "alamat"
        private const val KEY_GRUP = "grup_id"
        private const val KEY_TERMUAT = "termuat"
    }
}

private data class IsianTeks(val nama: String, val telepon: String, val email: String, val alamat: String)
