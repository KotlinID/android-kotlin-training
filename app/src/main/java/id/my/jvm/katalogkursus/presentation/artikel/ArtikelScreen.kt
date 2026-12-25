package id.my.jvm.katalogkursus.presentation.artikel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Artikel
import id.my.jvm.katalogkursus.presentation.components.BannerOffline
import id.my.jvm.katalogkursus.presentation.components.ErrorPenuh
import id.my.jvm.katalogkursus.presentation.components.KartuSkeleton
import id.my.jvm.katalogkursus.presentation.components.PesanKosong
import id.my.jvm.katalogkursus.presentation.components.keAppError
import id.my.jvm.katalogkursus.presentation.components.pesanRes
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import id.my.jvm.katalogkursus.util.keTanggalLokal
import java.time.Instant
import kotlinx.coroutines.flow.flowOf

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.27
 */

@Composable
fun ArtikelRoute(onBukaArtikel: (Int) -> Unit, modifier: Modifier = Modifier, viewModel: ArtikelViewModel = hiltViewModel()) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val online by viewModel.online.collectAsStateWithLifecycle()
    val items = viewModel.artikel.collectAsLazyPagingItems()

    ArtikelScreen(
        query = query,
        online = online,
        items = items,
        onQuery = viewModel::onQuery,
        onBukaArtikel = onBukaArtikel,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtikelScreen(
    query: String,
    online: Boolean,
    items: LazyPagingItems<Artikel>,
    onQuery: (String) -> Unit,
    onBukaArtikel: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val refresh = items.loadState.refresh
    val listState = rememberLazyListState()

    // true  = refresh dari tarik-ke-bawah / online kembali: data lama tetap tampil, gagal → Snackbar (slide 86).
    // false = pemuatan awal, query baru, atau "Coba lagi": hasil lama tidak relevan → skeleton, lalu hasil/error penuh.
    var pertahankanData by rememberSaveable { mutableStateOf(false) }
    val muatUlang = {
        pertahankanData = true
        items.refresh()
    }
    val cobaLagi = {
        pertahankanData = false
        items.retry()
    }

    // Query berubah → gulir ke atas (slide 93). Tidak dijalankan saat kembali dari detail/rotasi.
    var queryTerakhir by rememberSaveable { mutableStateOf(query) }
    LaunchedEffect(query) {
        if (query != queryTerakhir) {
            queryTerakhir = query
            pertahankanData = false
            listState.scrollToItem(0)
        }
    }

    // Kembali online setelah sempat offline → muat ulang otomatis (slide 82).
    var pernahOffline by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(online) {
        if (!online) {
            pernahOffline = true
        } else if (pernahOffline) {
            pernahOffline = false
            muatUlang()
        }
    }

    val tampilkanDataLama = pertahankanData && items.itemCount > 0
    LaunchedEffect(refresh) {
        if (refresh is LoadState.Error && tampilkanDataLama) {
            val alasan = resources.getString(refresh.error.keAppError().pesanRes())
            snackbar.showSnackbar(resources.getString(R.string.refresh_gagal, alasan))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.judul_artikel)) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            BannerOffline(visible = !online)
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                placeholder = { Text(stringResource(R.string.label_cari_artikel)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { onQuery("") }) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.cd_hapus_cari))
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            when {
                // Pemuatan pertama / query baru: skeleton, bukan spinner.
                refresh is LoadState.Loading && !tampilkanDataLama -> SkeletonDaftar()

                refresh is LoadState.Error && !tampilkanDataLama -> ErrorPenuh(
                    pesan = stringResource(refresh.error.keAppError().pesanRes()),
                    onCobaLagi = cobaLagi,
                )

                refresh is LoadState.NotLoading && items.itemCount == 0 -> PesanKosong(
                    if (query.isBlank()) {
                        stringResource(R.string.artikel_kosong)
                    } else {
                        stringResource(R.string.artikel_tidak_ditemukan, query.trim())
                    },
                )

                else -> DaftarArtikel(
                    items = items,
                    listState = listState,
                    onRefresh = muatUlang,
                    onBukaArtikel = onBukaArtikel,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DaftarArtikel(items: LazyPagingItems<Artikel>, listState: LazyListState, onRefresh: () -> Unit, onBukaArtikel: (Int) -> Unit) {
    PullToRefreshBox(
        // Saat refresh, data lama tetap tampil — tidak kembali ke layar loading penuh.
        isRefreshing = items.loadState.refresh is LoadState.Loading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(count = items.itemCount, key = items.itemKey { it.id }) { i ->
                items[i]?.let { artikel -> KartuArtikel(artikel, onClick = { onBukaArtikel(artikel.id) }) }
            }
            // Status halaman berikutnya tampil di bawah daftar (slide 92).
            when (val append = items.loadState.append) {
                is LoadState.Loading -> item(key = "append-loading") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is LoadState.Error -> item(key = "append-error") {
                    Column(
                        Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            stringResource(R.string.gagal_muat_halaman) + " — " +
                                stringResource(append.error.keAppError().pesanRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = items::retry) { Text(stringResource(R.string.tombol_coba_lagi)) }
                    }
                }

                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun SkeletonDaftar() {
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(5) { KartuSkeleton() }
    }
}

@Composable
fun KartuArtikel(artikel: Artikel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                artikel.kategori,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(artikel.judul, style = MaterialTheme.typography.titleMedium)
            Text(
                artikel.ringkasan,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.info_artikel, artikel.penulis, artikel.terbit?.keTanggalLokal().orEmpty()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

internal val previewArtikel = List(3) { i ->
    Artikel(
        id = i + 1,
        judul = "Mengenal Kotlin Coroutines dari Nol #${i + 1}",
        ringkasan = "Ringkasan artikel tentang kotlin coroutines untuk developer Android.",
        isi = "Isi artikel.",
        kategori = "Kotlin",
        penulis = "Ani Rahmawati",
        tags = listOf("kotlin", "android"),
        terbit = Instant.parse("2026-12-14T09:30:00Z"),
    )
}

@PreviewLightDark
@Composable
private fun ArtikelScreenPreview() {
    KatalogKursusTheme {
        ArtikelScreen(
            query = "",
            online = false,
            items = flowOf(PagingData.from(previewArtikel)).collectAsLazyPagingItems(),
            onQuery = {},
            onBukaArtikel = {},
        )
    }
}
