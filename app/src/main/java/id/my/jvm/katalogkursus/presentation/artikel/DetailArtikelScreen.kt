package id.my.jvm.katalogkursus.presentation.artikel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Artikel
import id.my.jvm.katalogkursus.presentation.components.ErrorPenuh
import id.my.jvm.katalogkursus.presentation.components.pesanRes
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import id.my.jvm.katalogkursus.util.keTanggalLokal

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.30
 */

@Composable
fun DetailArtikelRoute(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailArtikelViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DetailArtikelScreen(state = state, onKembali = onKembali, onCobaLagi = viewModel::muat, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailArtikelScreen(
    state: DetailArtikelUiState,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_detail_artikel)) },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.cd_kembali))
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state) {
                DetailArtikelUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is DetailArtikelUiState.Gagal -> ErrorPenuh(stringResource(state.error.pesanRes()), onCobaLagi)
                is DetailArtikelUiState.Sukses -> IsiArtikel(state.artikel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IsiArtikel(artikel: Artikel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(artikel.kategori, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(artikel.judul, style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.info_artikel, artikel.penulis, artikel.terbit?.keTanggalLokal().orEmpty()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            artikel.tags.forEach { tag -> SuggestionChip(onClick = {}, label = { Text("#$tag") }) }
        }
        Text(artikel.isi, style = MaterialTheme.typography.bodyLarge)
    }
}

@PreviewLightDark
@Composable
private fun DetailArtikelPreview() {
    KatalogKursusTheme {
        DetailArtikelScreen(state = DetailArtikelUiState.Sukses(previewArtikel.first()), onKembali = {}, onCobaLagi = {})
    }
}
