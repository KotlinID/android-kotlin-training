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
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.presentation.beranda.BerandaScreen
import id.my.jvm.katalogkursus.presentation.detail.DetailKursusScreen
import id.my.jvm.katalogkursus.presentation.form.FormPendaftaranScreen
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.40
 */

/** Lebar minimum (dp) untuk menampilkan daftar & detail berdampingan. */
private val LEBAR_TABLET = 600.dp

/**
 * Shell aplikasi Sesi 1. Belum memakai Navigation Compose (Sesi 2): layar yang tampil
 * ditentukan oleh state sederhana yang disimpan dengan rememberSaveable.
 */
@Composable
fun KatalogApp(
    modifier: Modifier = Modifier,
    daftarKursus: List<Kursus>,
) {
    var kursusId by rememberSaveable { mutableStateOf<Int?>(null) }
    var bukaForm by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val kursus = daftarKursus.firstOrNull { it.id == kursusId }

    val toggleFavorit: (Int) -> Unit = { id ->
        favorit = if (id in favorit) favorit - id else favorit + id
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val tablet = maxWidth >= LEBAR_TABLET

        BackHandler(enabled = bukaForm || (!tablet && kursus != null)) {
            if (bukaForm) bukaForm = false else kursusId = null
        }

        when {
            bukaForm && kursus != null ->
                FormPendaftaranScreen(kursus = kursus, onKembali = { bukaForm = false })

            tablet -> Row(Modifier.fillMaxSize()) {
                BerandaScreen(
                    daftarKursus = daftarKursus,
                    onKlikKursus = { kursusId = it.id },
                    terpilihId = kursusId,
                    modifier = Modifier.weight(0.45f),
                )
                VerticalDivider()
                Box(Modifier.weight(0.55f).fillMaxHeight()) {
                    if (kursus == null) {
                        PilihKursusPlaceholder()
                    } else {
                        DetailKursusScreen(
                            kursus = kursus,
                            favorit = kursus.id in favorit,
                            onToggleFavorit = { toggleFavorit(kursus.id) },
                            onDaftar = { bukaForm = true },
                        )
                    }
                }
            }

            kursus != null -> DetailKursusScreen(
                kursus = kursus,
                favorit = kursus.id in favorit,
                onToggleFavorit = { toggleFavorit(kursus.id) },
                onDaftar = { bukaForm = true },
                onKembali = { kursusId = null },
            )

            else -> BerandaScreen(
                daftarKursus = daftarKursus,
                onKlikKursus = { kursusId = it.id },
            )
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

@PreviewScreenSizes
@Composable
private fun KatalogAppPreview() {
    KatalogKursusTheme { KatalogApp(daftarKursus = previewKursus) }
}
