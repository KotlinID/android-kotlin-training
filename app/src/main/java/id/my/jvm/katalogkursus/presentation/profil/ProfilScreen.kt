package id.my.jvm.katalogkursus.presentation.profil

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Profil
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.presentation.components.KartuKursus
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import kotlinx.coroutines.flow.MutableStateFlow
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

data class ProfilUiState(
    val favorit: List<Kursus> = emptyList(),
    /** null selama memuat atau bila GET /profil gagal → tampil nama default. */
    val profil: Profil? = null,
)

@HiltViewModel
class ProfilViewModel @Inject constructor(
    repository: KursusRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    private val profil = MutableStateFlow<Profil?>(null)

    val uiState: StateFlow<ProfilUiState> =
        combine(repository.observeAll(), repository.observeFavorit(), profil) { kursus, favorit, p ->
            ProfilUiState(favorit = kursus.filter { it.id in favorit }, profil = p)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfilUiState())

    init {
        viewModelScope.launch {
            (auth.profil() as? AppResult.Ok)?.let { profil.value = it.data }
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
    ProfilScreen(
        state = state,
        onKlikKursus = onKlikKursus,
        onPengaturan = onPengaturan,
        onKeluar = { viewModel.onKeluar(onKeluar) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    state: ProfilUiState,
    onKlikKursus: (Int) -> Unit,
    onKeluar: () -> Unit,
    onPengaturan: () -> Unit = {},
    modifier: Modifier = Modifier,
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
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(
                            painterResource(R.drawable.ic_person),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(40.dp),
                        )
                    }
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
