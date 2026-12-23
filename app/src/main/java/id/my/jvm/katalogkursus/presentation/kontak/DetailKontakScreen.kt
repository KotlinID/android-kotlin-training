package id.my.jvm.katalogkursus.presentation.kontak

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.validation.ValidasiKontak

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
@Composable
fun DetailKontakRoute(
    onEdit: (Long) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailKontakViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DetailKontakScreen(
        state = state,
        onFavorit = viewModel::onFavorit,
        onHapus = { viewModel.hapus(it, onKembali) },
        onEdit = onEdit,
        onKembali = onKembali,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailKontakScreen(
    state: DetailKontakUiState,
    onFavorit: (Kontak) -> Unit,
    onHapus: (Kontak) -> Unit,
    onEdit: (Long) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val kontak = (state as? DetailKontakUiState.Ada)?.kontak
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    if (konfirmasiHapus && kontak != null) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text(stringResource(R.string.dialog_hapus_kontak_judul)) },
            text = { Text(stringResource(R.string.dialog_hapus_kontak_isi, kontak.nama)) },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiHapus = false
                    onHapus(kontak)
                }) { Text(stringResource(R.string.tombol_hapus)) }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = false }) { Text(stringResource(R.string.tombol_batal)) }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_detail_kontak)) },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.cd_kembali))
                    }
                },
                actions = {
                    if (kontak != null) {
                        IconButton(onClick = { onFavorit(kontak) }) {
                            Icon(
                                painterResource(if (kontak.favorit) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                                stringResource(if (kontak.favorit) R.string.cd_hapus_favorit else R.string.cd_tambah_favorit),
                            )
                        }
                        IconButton(onClick = { onEdit(kontak.id) }) {
                            Icon(painterResource(R.drawable.ic_edit), stringResource(R.string.cd_edit_kontak))
                        }
                        IconButton(onClick = { konfirmasiHapus = true }) {
                            Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.cd_hapus_kontak))
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            DetailKontakUiState.Memuat -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) { CircularProgressIndicator() }

            DetailKontakUiState.TidakAda -> Text(
                stringResource(R.string.kontak_tidak_ditemukan),
                modifier = Modifier
                    .padding(padding)
                    .padding(24.dp),
            )

            is DetailKontakUiState.Ada -> IsiDetail(state.kontak, state.namaGrup, Modifier.padding(padding))
        }
    }
}

@Composable
private fun IsiDetail(kontak: Kontak, namaGrup: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val tidakAdaAplikasi = stringResource(R.string.tidak_ada_aplikasi)

    /** Intent implisit (slide 87): sistem memilih aplikasi telepon / WhatsApp / email yang terpasang. */
    fun buka(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, tidakAdaAplikasi, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AvatarKontak(kontak.nama, ukuran = 96)
        Text(kontak.nama, style = MaterialTheme.typography.headlineSmall)
        // FlowRow: tombol pindah ke baris berikutnya bila tidak muat (3 tombol di layar sempit/huruf besar).
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onClick = { buka(Intent(Intent.ACTION_DIAL, "tel:${kontak.telepon}".toUri())) }) {
                Icon(painterResource(R.drawable.ic_call), null)
                Text(stringResource(R.string.aksi_telepon), Modifier.padding(start = 6.dp), maxLines = 1, softWrap = false)
            }
            FilledTonalButton(onClick = {
                buka(Intent(Intent.ACTION_VIEW, "https://wa.me/${ValidasiKontak.nomorWhatsApp(kontak.telepon)}".toUri()))
            }) {
                Icon(painterResource(R.drawable.ic_chat), null)
                Text(stringResource(R.string.aksi_whatsapp), Modifier.padding(start = 6.dp), maxLines = 1, softWrap = false)
            }
            if (kontak.email != null) {
                FilledTonalButton(onClick = { buka(Intent(Intent.ACTION_SENDTO, "mailto:${kontak.email}".toUri())) }) {
                    Icon(painterResource(R.drawable.ic_email), null)
                    Text(stringResource(R.string.aksi_email), Modifier.padding(start = 6.dp), maxLines = 1, softWrap = false)
                }
            }
        }
        HorizontalDivider()
        Column(Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text(kontak.telepon) },
                overlineContent = { Text(stringResource(R.string.label_telepon)) },
                leadingContent = { Icon(painterResource(R.drawable.ic_call), null) },
            )
            kontak.email?.let {
                ListItem(
                    headlineContent = { Text(it) },
                    overlineContent = { Text(stringResource(R.string.label_email)) },
                    leadingContent = { Icon(painterResource(R.drawable.ic_email), null) },
                )
            }
            ListItem(
                headlineContent = { Text(namaGrup ?: stringResource(R.string.tanpa_grup)) },
                overlineContent = { Text(stringResource(R.string.label_grup)) },
                leadingContent = { Icon(painterResource(R.drawable.ic_group), null) },
            )
            kontak.alamat?.let {
                ListItem(
                    headlineContent = { Text(it) },
                    overlineContent = { Text(stringResource(R.string.label_alamat)) },
                    leadingContent = { Icon(painterResource(R.drawable.ic_home), null) },
                )
            }
        }
    }
}
