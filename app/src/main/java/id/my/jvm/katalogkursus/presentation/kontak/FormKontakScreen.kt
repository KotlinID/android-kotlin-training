package id.my.jvm.katalogkursus.presentation.kontak

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme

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
fun FormKontakRoute(
    onSelesai: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormKontakViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.tersimpan) {
        if (state.tersimpan) onSelesai()
    }
    FormKontakScreen(
        state = state,
        onNama = viewModel::onNama,
        onTelepon = viewModel::onTelepon,
        onEmail = viewModel::onEmail,
        onAlamat = viewModel::onAlamat,
        onGrup = viewModel::onGrup,
        onSimpan = viewModel::simpan,
        onKembali = onKembali,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKontakScreen(
    state: FormKontakUiState,
    onNama: (String) -> Unit,
    onTelepon: (String) -> Unit,
    onEmail: (String) -> Unit,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    onAlamat: (String) -> Unit = {},
    onGrup: (Long?) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.modeEdit) R.string.judul_edit_kontak else R.string.judul_tambah_kontak)) },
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.nama,
                onValueChange = onNama,
                label = { Text(stringResource(R.string.label_nama_kontak)) },
                isError = state.errNama,
                supportingText = { if (state.errNama) Text(stringResource(R.string.error_nama_kontak)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.telepon,
                onValueChange = onTelepon,
                label = { Text(stringResource(R.string.label_telepon)) },
                isError = state.errTelepon != null,
                supportingText = {
                    when (val err = state.errTelepon) {
                        null -> Text(stringResource(R.string.bantuan_telepon))
                        FormKontakViewModel.ERR_FORMAT -> Text(stringResource(R.string.error_telepon))
                        else -> Text(err)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmail,
                label = { Text(stringResource(R.string.label_email_opsional)) },
                isError = state.errEmail,
                supportingText = { if (state.errEmail) Text(stringResource(R.string.error_email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.alamat,
                onValueChange = onAlamat,
                label = { Text(stringResource(R.string.label_alamat)) },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            PilihGrup(state = state, onGrup = onGrup)
            Button(
                onClick = onSimpan,
                enabled = !state.menyimpan,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.tombol_simpan))
            }
        }
    }
}

/** Dropdown grup (slide 96): ExposedDropdownMenuBox read-only, opsi pertama "Tanpa grup". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihGrup(state: FormKontakUiState, onGrup: (Long?) -> Unit) {
    var terbuka by remember { mutableStateOf(false) }
    val tanpaGrup = stringResource(R.string.tanpa_grup)
    val terpilih = state.daftarGrup.firstOrNull { it.id == state.grupId }?.nama ?: tanpaGrup
    ExposedDropdownMenuBox(expanded = terbuka, onExpandedChange = { terbuka = it }) {
        OutlinedTextField(
            value = terpilih,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_grup)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            DropdownMenuItem(text = { Text(tanpaGrup) }, onClick = {
                onGrup(null)
                terbuka = false
            })
            state.daftarGrup.forEach { grup ->
                DropdownMenuItem(text = { Text(grup.nama) }, onClick = {
                    onGrup(grup.id)
                    terbuka = false
                })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormKontakPreview() {
    KatalogKursusTheme {
        FormKontakScreen(
            state = FormKontakUiState(nama = "Kenny", telepon = "0812", errTelepon = FormKontakViewModel.ERR_FORMAT),
            onNama = {},
            onTelepon = {},
            onEmail = {},
            onSimpan = {},
            onKembali = {},
        )
    }
}
