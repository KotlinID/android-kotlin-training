package id.my.jvm.katalogkursus.presentation.grup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Grup
import id.my.jvm.katalogkursus.presentation.kontak.AvatarKontak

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
/** Daftar grup dari view RingkasanGrup (slide 55, 87): nama + jumlah anggota. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrupRoute(
    onBuka: (Long) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GrupViewModel = hiltViewModel(),
) {
    val daftar by viewModel.grup.collectAsStateWithLifecycle()
    val errorTambah by viewModel.errorTambah.collectAsStateWithLifecycle()
    var dialogTambah by rememberSaveable { mutableStateOf(false) }
    var namaBaru by rememberSaveable { mutableStateOf("") }
    var akanDihapus by rememberSaveable { mutableStateOf<Long?>(null) }
    val tutupDialogTambah = {
        dialogTambah = false
        namaBaru = ""
        viewModel.resetError()
    }

    if (dialogTambah) {
        AlertDialog(
            onDismissRequest = tutupDialogTambah,
            title = { Text(stringResource(R.string.judul_tambah_grup)) },
            text = {
                OutlinedTextField(
                    value = namaBaru,
                    onValueChange = {
                        namaBaru = it
                        viewModel.resetError()
                    },
                    label = { Text(stringResource(R.string.label_nama_grup)) },
                    isError = errorTambah != null,
                    supportingText = { errorTambah?.let { Text(it) } },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.tambah(namaBaru, berhasil = tutupDialogTambah)
                }) { Text(stringResource(R.string.tombol_simpan)) }
            },
            dismissButton = {
                TextButton(onClick = tutupDialogTambah) { Text(stringResource(R.string.tombol_batal)) }
            },
        )
    }
    val grupHapus = daftar?.firstOrNull { it.id == akanDihapus }
    if (grupHapus != null) {
        AlertDialog(
            onDismissRequest = { akanDihapus = null },
            title = { Text(stringResource(R.string.dialog_hapus_grup_judul)) },
            text = { Text(stringResource(R.string.dialog_hapus_grup_isi, grupHapus.nama, grupHapus.jumlah)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hapus(grupHapus)
                    akanDihapus = null
                }) { Text(stringResource(R.string.tombol_hapus)) }
            },
            dismissButton = {
                TextButton(onClick = { akanDihapus = null }) { Text(stringResource(R.string.tombol_batal)) }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_grup)) },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.cd_kembali))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { dialogTambah = true }) {
                Icon(painterResource(R.drawable.ic_add), stringResource(R.string.judul_tambah_grup))
            }
        },
    ) { padding ->
        val list = daftar
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp),
        ) {
            if (list != null && list.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.grup_kosong),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
            items(list.orEmpty(), key = { it.id }) { grup ->
                BarisGrup(grup, onClick = { onBuka(grup.id) }, onHapus = { akanDihapus = grup.id })
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun BarisGrup(grup: Grup, onClick: () -> Unit, onHapus: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(grup.nama) },
        supportingContent = { Text(pluralStringResource(R.plurals.jumlah_anggota, grup.jumlah, grup.jumlah)) },
        leadingContent = { Icon(painterResource(R.drawable.ic_group), null) },
        trailingContent = {
            IconButton(onClick = onHapus) {
                Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.cd_hapus_grup))
            }
        },
    )
}

/** Anggota satu grup — hasil @Relation + @Transaction (slide 51). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailGrupRoute(
    onBukaKontak: (Long) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailGrupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.grup?.nama ?: stringResource(R.string.judul_grup)) },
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
                .padding(padding),
            verticalArrangement = Arrangement.Top,
        ) {
            if (!state.memuat && state.anggota.isEmpty()) {
                Text(
                    stringResource(if (state.grup == null) R.string.grup_tidak_ditemukan else R.string.grup_tanpa_anggota),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
            }
            LazyColumn {
                items(state.anggota, key = { it.id }) { k ->
                    ListItem(
                        modifier = Modifier.clickable { onBukaKontak(k.id) },
                        headlineContent = { Text(k.nama) },
                        supportingContent = { Text(k.telepon) },
                        leadingContent = { AvatarKontak(k.nama) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
