package id.my.jvm.katalogkursus.presentation.profil

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import coil3.compose.AsyncImage
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.data.foto.FotoRepository
import id.my.jvm.katalogkursus.data.foto.UploadFotoWorker
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Profil
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.Event
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.presentation.components.KartuKursus
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
 * Date: 22/12/26
 * Time: 06.13
 */

data class ProfilUiState(
    val favorit: List<Kursus> = emptyList(),
    /** null selama memuat atau bila GET /profil gagal → tampil nama default. */
    val profil: Profil? = null,
    val foto: StatusFoto = StatusFoto.Diam,
)

/** Sesi 5: status unggah foto profil, diturunkan dari WorkInfo UploadFotoWorker. */
sealed interface StatusFoto {
    data object Diam : StatusFoto
    data object Menyiapkan : StatusFoto

    /** Antre: menunggu internet atau jeda sebelum mencoba lagi. */
    data object Menunggu : StatusFoto
    data class Mengunggah(val persen: Int) : StatusFoto
}

enum class PesanFoto { BERHASIL, GAGAL, TIDAK_TERBACA }

@HiltViewModel
class ProfilViewModel @Inject constructor(
    repository: KursusRepository,
    private val auth: AuthRepository,
    private val foto: FotoRepository,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val profil = MutableStateFlow<Profil?>(null)
    private val statusFoto = MutableStateFlow<StatusFoto>(StatusFoto.Diam)

    private val _pesan = Channel<PesanFoto>(Channel.BUFFERED)
    val pesan: Flow<PesanFoto> = _pesan.receiveAsFlow()

    val uiState: StateFlow<ProfilUiState> =
        combine(repository.observeAll(), repository.observeFavorit(), profil, statusFoto) { kursus, favorit, p, f ->
            ProfilUiState(favorit = kursus.filter { it.id in favorit }, profil = p, foto = f)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfilUiState())

    init {
        muatProfil()
        pantauUnggah()
    }

    private fun muatProfil() {
        viewModelScope.launch {
            (auth.profil() as? AppResult.Ok)?.let { profil.value = it.data }
        }
    }

    /** Sesi 5: Uri dari Photo Picker / kamera → kompres (Dispatchers.Default) → antre WorkManager. */
    fun pilihFoto(uri: Uri) {
        viewModelScope.launch {
            statusFoto.value = StatusFoto.Menyiapkan
            when (val hasil = foto.siapkan(uri)) {
                is AppResult.Ok -> foto.jadwalkanUnggah(hasil.data)

                is AppResult.Err -> {
                    statusFoto.value = StatusFoto.Diam
                    _pesan.send(PesanFoto.TIDAK_TERBACA)
                }
            }
        }
    }

    private fun pantauUnggah() {
        // Hasil akhir hanya diumumkan bila unggahan itu terlihat berjalan selama ViewModel ini hidup,
        // supaya WorkInfo SUCCEEDED lama tidak memunculkan Snackbar setiap kali layar dibuka.
        var dipantau = false
        viewModelScope.launch {
            foto.statusUnggah().collect { info ->
                when (info?.state) {
                    WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> {
                        dipantau = true
                        statusFoto.value = StatusFoto.Menunggu
                    }

                    WorkInfo.State.RUNNING -> {
                        dipantau = true
                        statusFoto.value = StatusFoto.Mengunggah(info.progress.getInt(UploadFotoWorker.KEY_PERSEN, 0))
                    }

                    WorkInfo.State.SUCCEEDED -> {
                        if (statusFoto.value != StatusFoto.Menyiapkan) statusFoto.value = StatusFoto.Diam
                        if (dipantau) {
                            dipantau = false
                            muatProfil() // avatar_url berganti versi → Coil memuat foto baru
                            analytics.event(Event.UNGGAH_FOTO)
                            _pesan.send(PesanFoto.BERHASIL)
                        }
                    }

                    WorkInfo.State.FAILED -> {
                        if (statusFoto.value != StatusFoto.Menyiapkan) statusFoto.value = StatusFoto.Diam
                        if (dipantau) {
                            dipantau = false
                            _pesan.send(PesanFoto.GAGAL)
                        }
                    }

                    WorkInfo.State.CANCELLED, null -> if (statusFoto.value != StatusFoto.Menyiapkan) statusFoto.value = StatusFoto.Diam
                }
            }
        }
    }

    /** Hapus sesi lalu panggil [selesai] untuk navigasi ke Login. */
    fun onKeluar(selesai: () -> Unit) {
        viewModelScope.launch {
            auth.logout()
            selesai()
        }
    }
}

@Composable
fun ProfilRoute(
    onKlikKursus: (Int) -> Unit,
    onPengaturan: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.pesan.collect {
            snackbar.showSnackbar(
                resources.getString(
                    when (it) {
                        PesanFoto.BERHASIL -> R.string.foto_berhasil
                        PesanFoto.GAGAL -> R.string.foto_gagal
                        PesanFoto.TIDAK_TERBACA -> R.string.foto_tidak_terbaca
                    },
                ),
            )
        }
    }

    // Photo Picker (slide 67): tanpa izin storage; Android memberi akses hanya ke foto yang dipilih.
    val pilihGaleri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::pilihFoto)
    }
    // Kamera (slide 69): aplikasi kamera menulis ke Uri FileProvider kita. Tanpa izin CAMERA karena
    // manifest tidak mendeklarasikannya. Uri disimpan saveable: Activity bisa dibuat ulang saat kamera terbuka.
    var uriKamera by rememberSaveable { mutableStateOf<String?>(null) }
    val ambilFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { berhasil ->
        uriKamera?.takeIf { berhasil }?.let { viewModel.pilihFoto(it.toUri()) }
    }

    ProfilScreen(
        state = state,
        onKlikKursus = onKlikKursus,
        onPengaturan = onPengaturan,
        onKeluar = { viewModel.onKeluar(onKeluar) },
        onPilihGaleri = { pilihGaleri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onAmbilFoto = {
            val uri = context.uriKameraBaru()
            uriKamera = uri.toString()
            ambilFoto.launch(uri)
        },
        snackbar = snackbar,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    state: ProfilUiState,
    onKlikKursus: (Int) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    onPengaturan: () -> Unit = {},
    onPilihGaleri: () -> Unit = {},
    onAmbilFoto: () -> Unit = {},
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var konfirmasiKeluar by rememberSaveable { mutableStateOf(false) }
    if (konfirmasiKeluar) {
        AlertDialog(
            onDismissRequest = { konfirmasiKeluar = false },
            title = { Text(stringResource(R.string.dialog_keluar_judul)) },
            text = { Text(stringResource(R.string.dialog_keluar_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiKeluar = false
                    onKeluar()
                }) { Text(stringResource(R.string.tombol_keluar)) }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiKeluar = false }) { Text(stringResource(R.string.dialog_keluar_batal)) }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { TopAppBar(title = { Text(stringResource(R.string.judul_profil)) }) },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Avatar(url = state.profil?.avatarUrl)
                    Column {
                        Text(state.profil?.nama ?: stringResource(R.string.nama_peserta), style = MaterialTheme.typography.titleLarge)
                        state.profil?.email?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            stringResource(R.string.jumlah_favorit, state.favorit.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                FotoProfilAksi(status = state.foto, onPilihGaleri = onPilihGaleri, onAmbilFoto = onAmbilFoto)
            }
            item {
                Text(
                    stringResource(R.string.kursus_favorit),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (state.favorit.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.favorit_kosong),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.favorit, key = { it.id }) { kursus ->
                KartuKursus(kursus = kursus, onClick = { onKlikKursus(kursus.id) })
            }
            item {
                OutlinedButton(
                    onClick = onPengaturan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.tombol_pengaturan))
                }
            }
            item {
                OutlinedButton(
                    onClick = { konfirmasiKeluar = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_logout), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.tombol_keluar))
                }
            }
        }
    }
}

/** Sesi 5 (slide 68): foto dimuat Coil lewat OkHttp aplikasi; ikon default bila belum ada / gagal. */
@Composable
private fun Avatar(url: String?, modifier: Modifier = Modifier) {
    val ikon = painterResource(R.drawable.ic_person)
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = modifier.size(64.dp)) {
        if (url == null) {
            Icon(
                ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(12.dp),
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = stringResource(R.string.cd_foto_profil),
                placeholder = ikon,
                error = ikon,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
    }
}

@Composable
private fun FotoProfilAksi(status: StatusFoto, onPilihGaleri: () -> Unit, onAmbilFoto: () -> Unit) {
    val sibuk = status != StatusFoto.Diam
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onPilihGaleri, enabled = !sibuk) { Text(stringResource(R.string.tombol_pilih_galeri)) }
            OutlinedButton(onClick = onAmbilFoto, enabled = !sibuk) { Text(stringResource(R.string.tombol_ambil_foto)) }
        }
        when (status) {
            StatusFoto.Diam -> Unit
            StatusFoto.Menyiapkan -> StatusFotoBaris(stringResource(R.string.foto_menyiapkan), null)
            StatusFoto.Menunggu -> StatusFotoBaris(stringResource(R.string.foto_menunggu), null)
            is StatusFoto.Mengunggah -> StatusFotoBaris(stringResource(R.string.foto_mengunggah, status.persen), status.persen / 100f)
        }
    }
}

@Composable
private fun StatusFotoBaris(teks: String, progres: Float?) {
    Text(teks, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (progres == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
    } else {
        LinearProgressIndicator(progress = { progres }, modifier = Modifier.fillMaxWidth())
    }
}

/** File baru di cache/kamera (dibagikan lewat FileProvider, lihat res/xml/file_paths.xml). */
private fun Context.uriKameraBaru(): Uri {
    val file = File(cacheDir, "kamera/foto-${System.currentTimeMillis()}.jpg").apply { parentFile?.mkdirs() }
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}

@PreviewLightDark
@Composable
private fun ProfilScreenPreview() {
    KatalogKursusTheme {
        ProfilScreen(
            state = ProfilUiState(
                favorit = previewKursus.take(2),
                profil = Profil(id = 1, nama = "Peserta Training", email = "peserta@contoh.id"),
            ),
            onKlikKursus = {},
            onKeluar = {},
        )
    }
}
