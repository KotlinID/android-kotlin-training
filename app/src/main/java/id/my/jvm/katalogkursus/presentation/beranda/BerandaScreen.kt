package id.my.jvm.katalogkursus.presentation.beranda

import id.my.jvm.katalogkursus.presentation.components.TestTag
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import id.my.jvm.katalogkursus.BuildConfig
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Urutan
import id.my.jvm.katalogkursus.presentation.components.EnvironmentBadge
import id.my.jvm.katalogkursus.presentation.components.KartuKursus
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import kotlinx.coroutines.delay

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.11
 */

/** Semua aksi pengguna di layar Beranda (event mengalir naik ke ViewModel). */
data class BerandaActions(
    val onKategori: (String) -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onToggleCari: () -> Unit = {},
    val onUrutan: (Urutan) -> Unit = {},
    val onKlikKursus: (Kursus) -> Unit = {},
    val onRefresh: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    state: BerandaUiState,
    actions: BerandaActions,
    modifier: Modifier = Modifier,
    showTerpilih: Boolean = false,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    /** Sesi 5: slot untuk kartu ajakan izin notifikasi (diisi BerandaRoute, kosong di preview). */
    ajakan: @Composable () -> Unit = {},
) {
    // Visibilitas bottom sheet hanya urusan tampilan, cukup disimpan di UI.
    var sheetUrutan by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.judul_beranda))
                        EnvironmentBadge(label = BuildConfig.ENV_LABEL, modifier = Modifier.padding(start = 8.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { sheetUrutan = true }) {
                        Icon(painterResource(R.drawable.ic_sort), contentDescription = stringResource(R.string.cd_urutkan))
                    }
                    IconButton(onClick = actions.onToggleCari) {
                        Icon(
                            painterResource(if (state.cariAktif) R.drawable.ic_close else R.drawable.ic_search),
                            contentDescription = stringResource(if (state.cariAktif) R.string.cd_tutup_cari else R.string.cd_cari),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (state.cariAktif) {
                KolomCari(
                    query = state.query,
                    onQueryChange = actions.onQueryChange,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            FilterKategori(
                kategori = Kursus.KATEGORI,
                terpilih = state.kategori,
                onPilih = actions.onKategori,
            )
            InfoSinkron(state.terakhirSinkron)
            ajakan()
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                // Sesi 4: tarik ke bawah untuk sinkron paksa; data lama tetap tampil selama & setelah gagal.
                PullToRefreshBox(
                    isRefreshing = state.menyegarkan,
                    onRefresh = actions.onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    DaftarKursus(
                        daftar = state.kursus,
                        onKlikKursus = actions.onKlikKursus,
                        terpilihId = if (showTerpilih) state.terpilihId else null,
                    )
                }
            }
        }
    }

    if (sheetUrutan) {
        ModalBottomSheet(onDismissRequest = { sheetUrutan = false }) {
            PilihUrutan(
                terpilih = state.urutan,
                onPilih = {
                    actions.onUrutan(it)
                    sheetUrutan = false
                },
            )
        }
    }
}

/** "Diperbarui 5 menit lalu" (slide 69). Dihitung ulang tiap menit selama layar tampil. */
@Composable
private fun InfoSinkron(terakhir: Long?, modifier: Modifier = Modifier) {
    var sekarang by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(terakhir) {
        while (true) {
            sekarang = System.currentTimeMillis()
            delay(60_000)
        }
    }
    val teks = when {
        terakhir == null -> stringResource(R.string.sinkron_belum)
        else -> {
            val menit = ((sekarang - terakhir).coerceAtLeast(0) / 60_000).toInt()
            when {
                menit < 1 -> stringResource(R.string.sinkron_baru_saja)
                menit < 60 -> pluralStringResource(R.plurals.sinkron_menit_lalu, menit, menit)
                else -> pluralStringResource(R.plurals.sinkron_jam_lalu, menit / 60, menit / 60)
            }
        }
    }
    Text(
        teks,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 16.dp),
    )
}

@Composable
fun KolomCari(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(R.string.label_cari)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun FilterKategori(
    kategori: List<String>,
    terpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(kategori, key = { it }) { k ->
            FilterChip(
                selected = k == terpilih,
                onClick = { onPilih(k) },
                label = { Text(k) },
            )
        }
    }
}

@Composable
fun DaftarKursus(
    daftar: List<Kursus>,
    onKlikKursus: (Kursus) -> Unit,
    modifier: Modifier = Modifier,
    terpilihId: Int? = null,
) {
    if (daftar.isEmpty()) {
        Column(
            modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.kosong),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag(TestTag.BERANDA_DAFTAR),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(daftar, key = { it.id }) { kursus ->
            KartuKursus(
                kursus = kursus,
                onClick = { onKlikKursus(kursus) },
                selected = kursus.id == terpilihId,
            )
        }
    }
}

/** Label tampilan untuk tiap urutan (resource Android tetap di presentation layer). */
val Urutan.label: Int
    get() = when (this) {
        Urutan.JUDUL -> R.string.urut_judul
        Urutan.TERMURAH -> R.string.urut_termurah
        Urutan.TERPOPULER -> R.string.urut_terpopuler
    }

@Composable
fun PilihUrutan(terpilih: Urutan, onPilih: (Urutan) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .selectableGroup()
            .padding(bottom = 24.dp),
    ) {
        Text(
            stringResource(R.string.judul_urutkan),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Urutan.entries.forEach { opsi ->
            ListItem(
                headlineContent = { Text(stringResource(opsi.label)) },
                leadingContent = { RadioButton(selected = opsi == terpilih, onClick = null) },
                modifier = Modifier.selectable(
                    selected = opsi == terpilih,
                    onClick = { onPilih(opsi) },
                    role = Role.RadioButton,
                ),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BerandaScreenPreview() {
    KatalogKursusTheme {
        BerandaScreen(state = BerandaUiState(kursus = previewKursus), actions = BerandaActions())
    }
}
