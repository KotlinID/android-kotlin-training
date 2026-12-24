package id.my.jvm.katalogkursus.presentation.beranda

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.components.pesanRes
import id.my.jvm.katalogkursus.presentation.detail.DetailKursusScreen
import id.my.jvm.katalogkursus.presentation.notifikasi.KartuIzinNotifikasi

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

/** Lebar minimum (dp) untuk menampilkan daftar & detail berdampingan. */
private val LEBAR_TABLET = 600.dp

/**
 * Route Beranda. Di HP, klik kartu → layar Detail (navigasi). Di tablet (≥ 600dp) daftar & detail
 * tampil berdampingan; tombol Daftar langsung ke Form.
 */
@Composable
fun BerandaRoute(
    onBukaDetail: (kursusId: Int) -> Unit,
    onDaftar: (kursusId: Int) -> Unit,
    onLihatPeserta: (kursusId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(Unit) {
        viewModel.gagalSegar.collect { error ->
            snackbar.showSnackbar(resources.getString(R.string.refresh_gagal, resources.getString(error.pesanRes())))
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val tablet = maxWidth >= LEBAR_TABLET
        val actions = BerandaActions(
            onKategori = viewModel::onKategori,
            onQueryChange = viewModel::onQueryChange,
            onToggleCari = viewModel::onToggleCari,
            onUrutan = viewModel::onUrutan,
            onKlikKursus = { if (tablet) viewModel.onPilih(it.id) else onBukaDetail(it.id) },
            onRefresh = viewModel::onRefresh,
        )

        if (!tablet) {
            BerandaScreen(state = state, actions = actions, snackbar = snackbar, ajakan = { KartuIzinNotifikasi() })
        } else {
            Row(Modifier.fillMaxSize()) {
                BerandaScreen(
                    state = state,
                    actions = actions,
                    showTerpilih = true,
                    snackbar = snackbar,
                    ajakan = { KartuIzinNotifikasi() },
                    modifier = Modifier.weight(0.45f),
                )
                VerticalDivider()
                Box(
                    Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                ) {
                    val kursus = state.terpilih
                    if (kursus == null) {
                        PilihKursusPlaceholder()
                    } else {
                        DetailKursusScreen(
                            kursus = kursus,
                            favorit = kursus.id in state.favorit,
                            onToggleFavorit = { viewModel.onToggleFavorit(kursus.id) },
                            onDaftar = { onDaftar(kursus.id) },
                            onLihatPeserta = { onLihatPeserta(kursus.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PilihKursusPlaceholder(modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.pilih_kursus),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
