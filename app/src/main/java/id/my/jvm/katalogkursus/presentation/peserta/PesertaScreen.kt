package id.my.jvm.katalogkursus.presentation.peserta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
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
import id.my.jvm.katalogkursus.domain.model.Peserta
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
 * Time: 10.53
 */

@Composable
fun PesertaRoute(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PesertaViewModel = hiltViewModel(),
) {
    val judul by viewModel.judulKursus.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    val online by viewModel.online.collectAsStateWithLifecycle()
    val items = viewModel.peserta.collectAsLazyPagingItems()

    PesertaScreen(
        judulKursus = judul,
        total = total,
        online = online,
        items = items,
        onKembali = onKembali,
        modifier = modifier,
    )
}

/**
 * Daftar peserta satu kursus (GET /kursus/{id}/pendaftaran, butuh login).
 * Pola state sama dengan layar Artikel: skeleton → data / kosong / error penuh; refresh tarik-ke-bawah
 * mempertahankan data lama dan menampilkan Snackbar bila gagal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesertaScreen(
    judulKursus: String?,
    total: Int?,
    online: Boolean,
    items: LazyPagingItems<Peserta>,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val refresh = items.loadState.refresh

    var pertahankanData by rememberSaveable { mutableStateOf(false) }
    val muatUlang = {
        pertahankanData = true
        items.refresh()
    }
    val cobaLagi = {
        pertahankanData = false
        items.retry()
    }

    // Kembali online setelah sempat offline → muat ulang otomatis.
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
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.judul_peserta))
                        if (judulKursus != null) {
                            Text(
                                judulKursus,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.cd_kembali))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            BannerOffline(visible = !online)
            when {
                refresh is LoadState.Loading && !tampilkanDataLama -> Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) { repeat(5) { KartuSkeleton() } }
                refresh is LoadState.Error && !tampilkanDataLama -> ErrorPenuh(
                    pesan = stringResource(refresh.error.keAppError().pesanRes()),
                    onCobaLagi = cobaLagi,
                )
                refresh is LoadState.NotLoading && items.itemCount == 0 ->
                    PesanKosong(stringResource(R.string.peserta_kosong))
                else -> ListPeserta(items = items, total = total, onRefresh = muatUlang)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListPeserta(
    items: LazyPagingItems<Peserta>,
    total: Int?,
    onRefresh: () -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = items.loadState.refresh is LoadState.Loading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (total != null) {
                item(key = "total") {
                    Text(
                        stringResource(R.string.jumlah_peserta, total),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
            items(count = items.itemCount, key = items.itemKey { it.id }) { i ->
                items[i]?.let { KartuPeserta(it) }
            }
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
fun KartuPeserta(peserta: Peserta, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            leadingContent = { Inisial(peserta.nama) },
            headlineContent = { Text(peserta.nama, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = {
                Column {
                    Text(peserta.email, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    peserta.terdaftarPada?.let {
                        Text(
                            stringResource(R.string.info_terdaftar, it.keTanggalLokal()),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            },
            trailingContent = { SuggestionChip(onClick = {}, label = { Text(peserta.level) }) },
        )
    }
}

/** Lingkaran berisi huruf pertama nama (dekoratif; nama sudah dibacakan di headline). */
@Composable
private fun Inisial(nama: String) {
    Box(
        Modifier
            .size(40.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            nama.trim().firstOrNull()?.uppercase().orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

internal val previewPeserta = listOf(
    Peserta(3, "Arafit", "arafit@contoh.id", "Mahir", Instant.parse("2026-12-23T03:10:00Z")),
    Peserta(2, "Mawan", "mawan@contoh.id", "Menengah", Instant.parse("2026-12-23T03:05:00Z")),
    Peserta(1, "Kenny", "kenny@contoh.id", "Pemula", Instant.parse("2026-12-23T03:00:00Z")),
)

@PreviewLightDark
@Composable
private fun PesertaPreview() {
    KatalogKursusTheme {
        PesertaScreen(
            judulKursus = "Kotlin Coroutines & Flow",
            total = previewPeserta.size,
            online = true,
            items = flowOf(PagingData.from(previewPeserta)).collectAsLazyPagingItems(),
            onKembali = {},
        )
    }
}
