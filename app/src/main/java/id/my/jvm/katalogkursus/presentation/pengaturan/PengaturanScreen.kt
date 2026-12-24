package id.my.jvm.katalogkursus.presentation.pengaturan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.BuildConfig
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.data.notifikasi.KanalNotifikasi
import id.my.jvm.katalogkursus.data.notifikasi.Notifier
import id.my.jvm.katalogkursus.data.notifikasi.PesanPush
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pengaturan
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.domain.monitoring.CrashReporter
import id.my.jvm.katalogkursus.domain.monitoring.FirebaseStatus
import id.my.jvm.katalogkursus.domain.repository.CsvRepository
import id.my.jvm.katalogkursus.domain.repository.DataLokalRepository
import id.my.jvm.katalogkursus.domain.repository.SettingRepository
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
 * Time: 06.49
 */
/** Hasil export/import CSV untuk Snackbar. */
sealed interface PesanCsv {
    data class Diekspor(val jumlah: Int) : PesanCsv
    data class Diimpor(val diimpor: Int, val dilewati: Int) : PesanCsv
    data object Gagal : PesanCsv
    data object DataDihapus : PesanCsv
}

@HiltViewModel
class PengaturanViewModel @Inject constructor(
    private val setting: SettingRepository,
    private val csv: CsvRepository,
    private val dataLokal: DataLokalRepository,
    firebase: FirebaseStatus,
    private val crash: CrashReporter,
    private val notifier: Notifier,
) : ViewModel() {

    /**
     * Sesi 5 (slide 98): simulasi push tanpa Firebase Console. Jalurnya sama dengan PushService:
     * data payload → PesanPush → Notifier. false bila izin notifikasi belum diberikan.
     */
    fun kirimNotifikasiUji(judul: String, isi: String): Boolean = notifier.tampilkan(
        PesanPush(judul = judul, isi = isi, kursusId = KURSUS_ID_UJI, kanal = KanalNotifikasi.PENGINGAT),
    )

    /** Sesi 5: true bila app di-build dengan app/google-services.json. */
    val firebaseAktif: Boolean = firebase.aktif

    /** Uji Crashlytics (slide 53, 99): crash sungguhan; laporan terkirim saat app dibuka lagi. */
    fun ujiCrash(): Nothing {
        crash.log("Tombol uji crash di Pengaturan")
        throw RuntimeException("Test Crash dari Pengaturan (Sesi 5)")
    }

    private val _sibuk = MutableStateFlow(false)
    val sibuk: StateFlow<Boolean> = _sibuk.asStateFlow()

    private val _pesan = Channel<PesanCsv>(Channel.BUFFERED)
    val pesan: Flow<PesanCsv> = _pesan.receiveAsFlow()

    fun ekspor(uri: String) = jalankan {
        when (val hasil = csv.ekspor(uri)) {
            is AppResult.Ok -> PesanCsv.Diekspor(hasil.data)
            is AppResult.Err -> PesanCsv.Gagal
        }
    }

    fun impor(uri: String) = jalankan {
        when (val hasil = csv.impor(uri)) {
            is AppResult.Ok -> PesanCsv.Diimpor(hasil.data.diimpor, hasil.data.dilewati)
            is AppResult.Err -> PesanCsv.Gagal
        }
    }

    fun hapusSemuaData() = jalankan {
        dataLokal.hapusSemua()
        PesanCsv.DataDihapus
    }

    private fun jalankan(blok: suspend () -> PesanCsv) {
        if (_sibuk.value) return
        viewModelScope.launch {
            _sibuk.value = true
            _pesan.send(blok())
            _sibuk.value = false
        }
    }

    val pengaturan: StateFlow<Pengaturan> = setting.pengaturan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Pengaturan())

    fun onTema(tema: Tema) {
        viewModelScope.launch { setting.setTema(tema) }
    }

    fun onUrutanKontak(urutan: UrutanKontak) {
        viewModelScope.launch { setting.setUrutanKontak(urutan) }
    }
}

@Composable
fun PengaturanRoute(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengaturanViewModel = hiltViewModel(),
) {
    val pengaturan by viewModel.pengaturan.collectAsStateWithLifecycle()
    val sibuk by viewModel.sibuk.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text(stringResource(R.string.dialog_hapus_data_judul)) },
            text = { Text(stringResource(R.string.dialog_hapus_data_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiHapus = false
                    viewModel.hapusSemuaData()
                }) { Text(stringResource(R.string.tombol_hapus), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = false }) { Text(stringResource(R.string.tombol_batal)) }
            },
        )
    }

    // Storage Access Framework (slide 22, 97): pengguna memilih lokasi file, aplikasi tidak butuh izin storage.
    val pilihTujuanEkspor = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.ekspor(it.toString()) }
    }
    val pilihFileImpor = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.impor(it.toString()) }
    }

    LaunchedEffect(Unit) {
        viewModel.pesan.collect { p ->
            val teks = when (p) {
                is PesanCsv.Diekspor -> resources.getQuantityString(R.plurals.csv_diekspor, p.jumlah, p.jumlah)
                is PesanCsv.Diimpor -> resources.getString(R.string.csv_diimpor, p.diimpor, p.dilewati)
                PesanCsv.Gagal -> resources.getString(R.string.csv_gagal)
                PesanCsv.DataDihapus -> resources.getString(R.string.data_lokal_dihapus)
            }
            snackbar.showSnackbar(teks)
        }
    }

    PengaturanScreen(
        pengaturan = pengaturan,
        onTema = viewModel::onTema,
        onUrutanKontak = viewModel::onUrutanKontak,
        onKembali = onKembali,
        modifier = modifier,
        snackbar = snackbar,
        tambahan = {
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.pengaturan_data_kontak), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.pengaturan_data_kontak_info),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { pilihTujuanEkspor.launch(NAMA_FILE_EKSPOR) }, enabled = !sibuk) {
                    Text(stringResource(R.string.tombol_ekspor_csv))
                }
                OutlinedButton(
                    onClick = { pilihFileImpor.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                    enabled = !sibuk,
                ) {
                    Text(stringResource(R.string.tombol_impor_csv))
                }
            }
            if (sibuk) LinearProgressIndicator(Modifier.fillMaxWidth())
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.pengaturan_privasi), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.pengaturan_privasi_info),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = { konfirmasiHapus = true }, enabled = !sibuk) {
                Text(stringResource(R.string.tombol_hapus_data_lokal), color = MaterialTheme.colorScheme.error)
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.pengaturan_firebase), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    if (viewModel.firebaseAktif) R.string.pengaturan_firebase_aktif else R.string.pengaturan_firebase_tidak_aktif,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (BuildConfig.DEBUG) {
                OutlinedButton(onClick = {
                    val ok = viewModel.kirimNotifikasiUji(
                        resources.getString(R.string.notifikasi_uji_judul),
                        resources.getString(R.string.notifikasi_uji_isi),
                    )
                    if (!ok) scope.launch { snackbar.showSnackbar(resources.getString(R.string.notifikasi_uji_tidak_diizinkan)) }
                }) {
                    Text(stringResource(R.string.tombol_notifikasi_uji))
                }
            }
            // Hanya build debug: tombol yang sengaja membuat aplikasi crash tidak boleh ada di rilis.
            if (BuildConfig.DEBUG && viewModel.firebaseAktif) {
                OutlinedButton(onClick = { viewModel.ujiCrash() }) {
                    Text(stringResource(R.string.tombol_uji_crash))
                }
            }
        },
    )
}

private const val NAMA_FILE_EKSPOR = "kontak.csv"

/** Kursus contoh untuk notifikasi uji: "Arsitektur Aplikasi Android" di data mock & server. */
private const val KURSUS_ID_UJI = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    pengaturan: Pengaturan,
    onTema: (Tema) -> Unit,
    onUrutanKontak: (UrutanKontak) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    tambahan: @Composable () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_pengaturan)) },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.cd_kembali))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GrupPilihan(
                judul = R.string.pengaturan_tema,
                opsi = Tema.entries,
                terpilih = pengaturan.tema,
                label = { it.label },
                onPilih = onTema,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            GrupPilihan(
                judul = R.string.pengaturan_urutan_kontak,
                opsi = UrutanKontak.entries,
                terpilih = pengaturan.urutanKontak,
                label = { it.label },
                onPilih = onUrutanKontak,
            )
            tambahan()
        }
    }
}

@Composable
private fun <T> GrupPilihan(
    @StringRes judul: Int,
    opsi: List<T>,
    terpilih: T,
    label: (T) -> Int,
    onPilih: (T) -> Unit,
) {
    Text(stringResource(judul), style = MaterialTheme.typography.titleMedium)
    Column(Modifier.selectableGroup()) {
        opsi.forEach { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(selected = item == terpilih, onClick = { onPilih(item) }, role = Role.RadioButton)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = item == terpilih, onClick = null)
                Text(stringResource(label(item)), Modifier.padding(start = 12.dp))
            }
        }
    }
}

private val Tema.label: Int
    get() = when (this) {
        Tema.SISTEM -> R.string.tema_sistem
        Tema.TERANG -> R.string.tema_terang
        Tema.GELAP -> R.string.tema_gelap
    }

private val UrutanKontak.label: Int
    get() = when (this) {
        UrutanKontak.NAMA -> R.string.urutan_kontak_nama
        UrutanKontak.TERBARU -> R.string.urutan_kontak_terbaru
    }

@Preview(showBackground = true)
@Composable
private fun PengaturanPreview() {
    KatalogKursusTheme {
        PengaturanScreen(Pengaturan(tema = Tema.GELAP), onTema = {}, onUrutanKontak = {}, onKembali = {})
    }
}
