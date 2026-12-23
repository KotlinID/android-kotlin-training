package id.my.jvm.katalogkursus.presentation.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.presentation.components.KursusGambar
import id.my.jvm.katalogkursus.presentation.components.gambarKategori
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import id.my.jvm.katalogkursus.util.toRupiah

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.30
 */

/** Route Detail: mengambil ViewModel (di-scope ke back stack entry) lalu meneruskan state ke Screen. */
@Composable
fun DetailRoute(
    onDaftar: (kursusId: Int) -> Unit,
    onLihatPeserta: (kursusId: Int) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        DetailUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        DetailUiState.TidakDitemukan -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.kursus_tidak_ditemukan), style = MaterialTheme.typography.bodyLarge)
        }
        is DetailUiState.Sukses -> DetailKursusScreen(
            kursus = s.kursus,
            favorit = s.favorit,
            onToggleFavorit = viewModel::onToggleFavorit,
            onDaftar = { onDaftar(s.kursus.id) },
            onLihatPeserta = { onLihatPeserta(s.kursus.id) },
            onKembali = onKembali,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailKursusScreen(
    kursus: Kursus,
    favorit: Boolean,
    onToggleFavorit: () -> Unit,
    onDaftar: () -> Unit,
    onLihatPeserta: () -> Unit,
    modifier: Modifier = Modifier,
    onKembali: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_detail)) },
                navigationIcon = {
                    if (onKembali != null) {
                        IconButton(onClick = onKembali) {
                            Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.cd_kembali))
                        }
                    }
                },
                actions = { TombolFavorit(favorit = favorit, onToggle = onToggleFavorit) },
            )
        },
    ) { padding ->
        DetailKursusContent(
            kursus = kursus,
            onDaftar = onDaftar,
            onLihatPeserta = onLihatPeserta,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun DetailKursusContent(
    kursus: Kursus,
    onDaftar: () -> Unit,
    onLihatPeserta: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KursusGambar(
            gambar = gambarKategori(kursus.kategori),
            contentDescription = stringResource(R.string.cd_gambar_kursus, kursus.judul),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        )
        Text(kursus.judul, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text(kursus.kategori) })
            AssistChip(onClick = {}, label = { Text(kursus.level) })
            AssistChip(
                onClick = {},
                label = { Text(stringResource(R.string.jumlah_materi, kursus.jumlahMateri)) },
            )
        }
        Text(
            stringResource(R.string.jumlah_peserta, kursus.peserta),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Harga(kursus)
        DeskripsiSelengkapnya(kursus.deskripsi)
        Button(onClick = onDaftar, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.tombol_daftar_kursus))
        }
        OutlinedButton(onClick = onLihatPeserta, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.tombol_lihat_peserta))
        }
    }
}

/** Harga coret (harga normal) diikuti harga promo, memakai AnnotatedString. */
@Composable
fun Harga(kursus: Kursus, modifier: Modifier = Modifier) {
    val gratis = stringResource(R.string.gratis)
    val coret = SpanStyle(
        textDecoration = TextDecoration.LineThrough,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val utama = SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    val teks: AnnotatedString = buildAnnotatedString {
        if (kursus.diskon) {
            withStyle(coret) { append(kursus.hargaNormal.toRupiah()) }
            append("  ")
        }
        withStyle(utama) { append(if (kursus.gratis) gratis else kursus.harga.toRupiah()) }
    }
    Text(teks, style = MaterialTheme.typography.titleLarge, modifier = modifier)
}

@Composable
fun DeskripsiSelengkapnya(deskripsi: String, modifier: Modifier = Modifier) {
    var terbuka by rememberSaveable { mutableStateOf(false) }
    Column(modifier.animateContentSize()) {
        Text(
            deskripsi,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (terbuka) Int.MAX_VALUE else 2,
            overflow = TextOverflow.Ellipsis,
        )
        TextButton(onClick = { terbuka = !terbuka }) {
            Text(stringResource(if (terbuka) R.string.lebih_sedikit else R.string.selengkapnya))
        }
    }
}

@Composable
fun TombolFavorit(favorit: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val warna by animateColorAsState(
        targetValue = if (favorit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "warnaFavorit",
    )
    IconToggleButton(checked = favorit, onCheckedChange = { onToggle() }, modifier = modifier) {
        Icon(
            painterResource(if (favorit) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
            contentDescription = stringResource(if (favorit) R.string.cd_hapus_favorit else R.string.cd_tambah_favorit),
            tint = warna,
        )
    }
}

@PreviewLightDark
@Composable
private fun DetailKursusPreview() {
    KatalogKursusTheme {
        DetailKursusScreen(
            kursus = previewKursus[1],
            favorit = true,
            onToggleFavorit = {},
            onDaftar = {},
            onLihatPeserta = {},
            onKembali = {},
        )
    }
}
