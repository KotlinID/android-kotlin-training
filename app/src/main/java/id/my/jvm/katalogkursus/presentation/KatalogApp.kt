package id.my.jvm.katalogkursus.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.beranda.BerandaActions
import id.my.jvm.katalogkursus.presentation.beranda.BerandaScreen
import id.my.jvm.katalogkursus.presentation.beranda.BerandaViewModel
import id.my.jvm.katalogkursus.presentation.detail.DetailKursusScreen
import id.my.jvm.katalogkursus.presentation.form.FormPendaftaranScreen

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

/** Lebar minimum (dp) untuk menampilkan daftar & detail berdampingan. */
private val LEBAR_TABLET = 600.dp

/**
 * Route Beranda: satu-satunya tempat yang mengambil ViewModel. State mengalir turun ke
 * Screen yang stateless, event naik ke ViewModel lewat lambda (unidirectional data flow).
 */
@Composable
fun KatalogApp(
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var bukaForm by rememberSaveable { mutableStateOf(false) }
    val kursus = state.terpilih

    val actions = BerandaActions(
        onKategori = viewModel::onKategori,
        onQueryChange = viewModel::onQueryChange,
        onToggleCari = viewModel::onToggleCari,
        onUrutan = viewModel::onUrutan,
        onKlikKursus = { viewModel.onPilih(it.id) },
    )

    BoxWithConstraints(modifier.fillMaxSize()) {
        val tablet = maxWidth >= LEBAR_TABLET

        BackHandler(enabled = bukaForm || (!tablet && kursus != null)) {
            if (bukaForm) bukaForm = false else viewModel.onPilih(null)
        }

        when {
            bukaForm && kursus != null ->
                FormPendaftaranScreen(kursus = kursus, onKembali = { bukaForm = false })

            tablet -> Row(Modifier.fillMaxSize()) {
                BerandaScreen(
                    state = state,
                    actions = actions,
                    showTerpilih = true,
                    modifier = Modifier.weight(0.45f),
                )
                VerticalDivider()
                Box(
                    Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                ) {
                    if (kursus == null) {
                        PilihKursusPlaceholder()
                    } else {
                        DetailKursusScreen(
                            kursus = kursus,
                            favorit = kursus.id in state.favorit,
                            onToggleFavorit = { viewModel.onToggleFavorit(kursus.id) },
                            onDaftar = { bukaForm = true },
                        )
                    }
                }
            }

            kursus != null -> DetailKursusScreen(
                kursus = kursus,
                favorit = kursus.id in state.favorit,
                onToggleFavorit = { viewModel.onToggleFavorit(kursus.id) },
                onDaftar = { bukaForm = true },
                onKembali = { viewModel.onPilih(null) },
            )

            else -> BerandaScreen(state = state, actions = actions)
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
