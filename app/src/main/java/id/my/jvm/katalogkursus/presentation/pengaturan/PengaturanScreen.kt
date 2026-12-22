package id.my.jvm.katalogkursus.presentation.pengaturan

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Pengaturan
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.domain.repository.SettingRepository
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.49
 */
@HiltViewModel
class PengaturanViewModel @Inject constructor(
    private val setting: SettingRepository,
) : ViewModel() {

    val pengaturan: StateFlow<Pengaturan> = setting.pengaturan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Pengaturan())

    fun onTema(tema: Tema) {
        viewModelScope.launch { setting.setTema(tema) }
    }

    fun onUrutanKontak(urutan: UrutanKontak) {
        viewModelScope.launch { setting.setUrutanKontak(urutan) }
    }
}

@Composable
fun PengaturanRoute(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengaturanViewModel = hiltViewModel(),
) {
    val pengaturan by viewModel.pengaturan.collectAsStateWithLifecycle()
    PengaturanScreen(
        pengaturan = pengaturan,
        onTema = viewModel::onTema,
        onUrutanKontak = viewModel::onUrutanKontak,
        onKembali = onKembali,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    pengaturan: Pengaturan,
    onTema: (Tema) -> Unit,
    onUrutanKontak: (UrutanKontak) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    tambahan: @Composable () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_pengaturan)) },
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
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GrupPilihan(
                judul = R.string.pengaturan_tema,
                opsi = Tema.entries,
                terpilih = pengaturan.tema,
                label = { it.label },
                onPilih = onTema,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            GrupPilihan(
                judul = R.string.pengaturan_urutan_kontak,
                opsi = UrutanKontak.entries,
                terpilih = pengaturan.urutanKontak,
                label = { it.label },
                onPilih = onUrutanKontak,
            )
            tambahan()
        }
    }
}

@Composable
private fun <T> GrupPilihan(
    @StringRes judul: Int,
    opsi: List<T>,
    terpilih: T,
    label: (T) -> Int,
    onPilih: (T) -> Unit,
) {
    Text(stringResource(judul), style = MaterialTheme.typography.titleMedium)
    Column(Modifier.selectableGroup()) {
        opsi.forEach { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(selected = item == terpilih, onClick = { onPilih(item) }, role = Role.RadioButton)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = item == terpilih, onClick = null)
                Text(stringResource(label(item)), Modifier.padding(start = 12.dp))
            }
        }
    }
}

private val Tema.label: Int
    get() = when (this) {
        Tema.SISTEM -> R.string.tema_sistem
        Tema.TERANG -> R.string.tema_terang
        Tema.GELAP -> R.string.tema_gelap
    }

private val UrutanKontak.label: Int
    get() = when (this) {
        UrutanKontak.NAMA -> R.string.urutan_kontak_nama
        UrutanKontak.TERBARU -> R.string.urutan_kontak_terbaru
    }

@Preview(showBackground = true)
@Composable
private fun PengaturanPreview() {
    KatalogKursusTheme {
        PengaturanScreen(Pengaturan(tema = Tema.GELAP), onTema = {}, onUrutanKontak = {}, onKembali = {})
    }
}
