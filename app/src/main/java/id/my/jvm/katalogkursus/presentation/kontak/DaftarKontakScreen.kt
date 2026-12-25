package id.my.jvm.katalogkursus.presentation.kontak

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.56
 */
/** Key navigation result: Form Kontak menulis `true` ke SavedStateHandle entry Daftar Kontak. */
const val KONTAK_TERSIMPAN = "kontak_tersimpan"

/**
 * @param tersimpan navigation result dari Form (slide 92). Snackbar-nya ditampilkan di Scaffold layar ini
 * sehingga FAB ikut terangkat, bukan tertutup Snackbar milik Scaffold luar.
 */
@Composable
fun DaftarKontakRoute(
    onBuka: (Long) -> Unit,
    onTambah: () -> Unit,
    modifier: Modifier = Modifier,
    onGrup: () -> Unit = {},
    tersimpan: StateFlow<Boolean> = MutableStateFlow(false),
    onTersimpanDitampilkan: () -> Unit = {},
    viewModel: DaftarKontakViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    // Effect tidak di-key dengan nilai flag: reset ke false tidak boleh membatalkan Snackbar yang sedang tampil.
    LaunchedEffect(tersimpan) {
        tersimpan.filter { it }.collect {
            onTersimpanDitampilkan()
            launch { snackbar.showSnackbar(resources.getString(R.string.kontak_tersimpan)) }
        }
    }

    // Event sekali jalan dari ViewModel → Snackbar dengan aksi Batal (undo).
    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is KontakEvent.Dihapus -> {
                    snackbar.currentSnackbarData?.dismiss()
                    val hasil = snackbar.showSnackbar(
                        message = resources.getString(R.string.kontak_dihapus),
                        actionLabel = resources.getString(R.string.tombol_batal),
                        duration = SnackbarDuration.Long,
                    )
                    if (hasil == SnackbarResult.ActionPerformed) viewModel.batalHapus(event.kontak)
                }
            }
        }
    }

    DaftarKontakScreen(
        state = state,
        snackbar = snackbar,
        onQuery = viewModel::onQuery,
        onHanyaFavorit = viewModel::onHanyaFavorit,
        onUrutan = viewModel::onUrutan,
        onFavorit = viewModel::onFavorit,
        onHapus = viewModel::hapus,
        onBuka = onBuka,
        onTambah = onTambah,
        onGrup = onGrup,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarKontakScreen(
    state: DaftarKontakUiState,
    onQuery: (String) -> Unit,
    onHanyaFavorit: (Boolean) -> Unit,
    onUrutan: (UrutanKontak) -> Unit,
    onFavorit: (Kontak) -> Unit,
    onHapus: (Kontak) -> Unit,
    onBuka: (Long) -> Unit,
    onTambah: () -> Unit,
    modifier: Modifier = Modifier,
    onGrup: () -> Unit = {},
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var menuUrut by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_kontak)) },
                actions = {
                    IconButton(onClick = onGrup) {
                        Icon(painterResource(R.drawable.ic_group), stringResource(R.string.cd_buka_grup))
                    }
                    Box {
                        IconButton(onClick = { menuUrut = true }) {
                            Icon(painterResource(R.drawable.ic_sort), stringResource(R.string.cd_urutkan_kontak))
                        }
                        DropdownMenu(expanded = menuUrut, onDismissRequest = { menuUrut = false }) {
                            UrutanKontak.entries.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(u.label)) },
                                    onClick = {
                                        onUrutan(u)
                                        menuUrut = false
                                    },
                                    trailingIcon = {
                                        if (u == state.urutan) Icon(painterResource(R.drawable.ic_check), null)
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Icon(painterResource(R.drawable.ic_add), stringResource(R.string.cd_tambah_kontak))
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text(stringResource(R.string.cari_kontak)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQuery("") }) {
                            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.cd_hapus_pencarian))
                        }
                    }
                },
                singleLine = true,
            )
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = state.hanyaFavorit,
                    onClick = { onHanyaFavorit(!state.hanyaFavorit) },
                    label = { Text(stringResource(R.string.filter_favorit)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_favorite), null, Modifier.size(18.dp)) },
                )
                Text(
                    stringResource(R.string.jumlah_kontak, state.kontak.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!state.memuat && state.kontak.isEmpty()) {
                Text(
                    stringResource(
                        if (state.query.isBlank() && !state.hanyaFavorit) R.string.kontak_kosong else R.string.kontak_tidak_cocok,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                )
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                items(state.kontak, key = { it.id }) { kontak ->
                    BarisKontakSwipe(
                        kontak = kontak,
                        onHapus = { onHapus(kontak) },
                        onFavorit = { onFavorit(kontak) },
                        onClick = { onBuka(kontak.id) },
                        modifier = Modifier.animateItem(),
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

/** Geser ke kiri untuk menghapus (slide 92). */
@Composable
private fun BarisKontakSwipe(
    kontak: Kontak,
    onHapus: () -> Unit,
    onFavorit: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // remember, BUKAN rememberSwipeToDismissBoxState() (rememberSaveable): LazyColumn menyimpan state saveable
    // per key item. Saat kontak dipulihkan lewat "Batal", state lama (EndToStart) ikut kembali dan
    // onDismiss terpanggil lagi → kontak terhapus dua kali.
    val ambang = SwipeToDismissBoxDefaults.positionalThreshold
    val swipe = remember { SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, ambang) }
    SwipeToDismissBox(
        state = swipe,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        onDismiss = { if (it == SwipeToDismissBoxValue.EndToStart) onHapus() },
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    stringResource(R.string.cd_hapus_kontak),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        ListItem(
            modifier = Modifier.clickable(onClick = onClick),
            headlineContent = { Text(kontak.nama) },
            supportingContent = { Text(kontak.telepon) },
            leadingContent = { AvatarKontak(kontak.nama) },
            trailingContent = {
                IconButton(onClick = onFavorit) {
                    Icon(
                        painterResource(if (kontak.favorit) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                        stringResource(if (kontak.favorit) R.string.cd_hapus_favorit else R.string.cd_tambah_favorit),
                        tint = if (kontak.favorit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }
}

/** Lingkaran berisi huruf pertama nama. */
@Composable
fun AvatarKontak(nama: String, modifier: Modifier = Modifier, ukuran: Int = 40) {
    Box(
        modifier
            .size(ukuran.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            nama.trim().take(1).uppercase(),
            style = if (ukuran > 48) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

internal val UrutanKontak.label: Int
    get() = when (this) {
        UrutanKontak.NAMA -> R.string.urutan_kontak_nama
        UrutanKontak.TERBARU -> R.string.urutan_kontak_terbaru
    }

@Preview(showBackground = true)
@Composable
private fun DaftarKontakPreview() {
    KatalogKursusTheme {
        DaftarKontakScreen(
            state = DaftarKontakUiState(
                memuat = false,
                kontak = listOf(
                    Kontak(1, "Agil", "082222222", favorit = true),
                    Kontak(2, "Hendi", "081111111"),
                ),
            ),
            onQuery = {},
            onHanyaFavorit = {},
            onUrutan = {},
            onFavorit = {},
            onHapus = {},
            onBuka = {},
            onTambah = {},
        )
    }
}
