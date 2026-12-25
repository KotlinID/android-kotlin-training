package id.my.jvm.katalogkursus.presentation.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.presentation.components.TestTag
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme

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

/**
 * Route Form: menangani event sekali jalan dari state. Navigasi tidak dilakukan di ViewModel,
 * melainkan lewat lambda [onTerdaftar] dari NavHost.
 */
@Composable
fun FormPendaftaranRoute(
    onTerdaftar: (judulKursus: String) -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.terdaftar) {
        if (state.terdaftar) {
            onTerdaftar(state.kursus?.judul.orEmpty())
            viewModel.onTerdaftarDitangani()
        }
    }

    FormPendaftaranScreen(
        state = state,
        actions = FormActions(
            onNama = viewModel::onNama,
            onEmail = viewModel::onEmail,
            onLevel = viewModel::onLevel,
            onSetuju = viewModel::onSetuju,
            onDaftar = viewModel::daftar,
            onErrorDitampilkan = viewModel::onErrorDitampilkan,
            onKembali = onKembali,
        ),
        modifier = modifier,
    )
}

data class FormActions(
    val onNama: (String) -> Unit = {},
    val onEmail: (String) -> Unit = {},
    val onLevel: (String) -> Unit = {},
    val onSetuju: (Boolean) -> Unit = {},
    val onDaftar: () -> Unit = {},
    val onErrorDitampilkan: () -> Unit = {},
    val onKembali: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPendaftaranScreen(state: FormUiState, actions: FormActions, modifier: Modifier = Modifier) {
    // Dialog konfirmasi hanya urusan tampilan.
    var dialogBatal by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val mintaKembali = { if (state.adaIsian) dialogBatal = true else actions.onKembali() }
    BackHandler(enabled = state.adaIsian || state.mengirim) {
        if (!state.mengirim) dialogBatal = true
    }

    state.pesanError?.let { pesan ->
        LaunchedEffect(pesan) {
            snackbar.showSnackbar(resources.getString(pesan))
            actions.onErrorDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_form)) },
                navigationIcon = {
                    IconButton(onClick = mintaKembali, enabled = !state.mengirim) {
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
            Text(state.kursus?.judul.orEmpty(), style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = state.nama,
                onValueChange = actions.onNama,
                label = { Text(stringResource(R.string.label_nama)) },
                isError = state.namaError,
                supportingText = if (state.namaError) {
                    { Text(stringResource(R.string.error_nama)) }
                } else {
                    null
                },
                singleLine = true,
                enabled = !state.mengirim,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth().testTag(TestTag.FORM_NAMA),
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = actions.onEmail,
                label = { Text(stringResource(R.string.label_email)) },
                isError = state.emailError,
                supportingText = if (state.emailError) {
                    { Text(stringResource(R.string.error_email)) }
                } else {
                    null
                },
                singleLine = true,
                enabled = !state.mengirim,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().testTag(TestTag.FORM_EMAIL),
            )

            Text(stringResource(R.string.label_level), style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                Kursus.LEVEL.forEach { opsi ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = opsi == state.level,
                                enabled = !state.mengirim,
                                onClick = { actions.onLevel(opsi) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = opsi == state.level, onClick = null, enabled = !state.mengirim)
                        Text(opsi, Modifier.padding(start = 12.dp))
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = state.setuju,
                        enabled = !state.mengirim,
                        onValueChange = actions.onSetuju,
                        role = Role.Checkbox,
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = state.setuju, onCheckedChange = null, enabled = !state.mengirim)
                Text(stringResource(R.string.label_setuju), Modifier.padding(start = 12.dp))
            }

            Button(
                onClick = actions.onDaftar,
                enabled = state.bisaDaftar,
                modifier = Modifier.fillMaxWidth().testTag(TestTag.FORM_DAFTAR),
            ) {
                if (state.mengirim) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.tombol_daftar))
                }
            }
        }
    }

    if (dialogBatal) {
        AlertDialog(
            onDismissRequest = { dialogBatal = false },
            title = { Text(stringResource(R.string.dialog_batal_judul)) },
            text = { Text(stringResource(R.string.dialog_batal_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    dialogBatal = false
                    actions.onKembali()
                }) { Text(stringResource(R.string.dialog_batal_ya)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogBatal = false }) { Text(stringResource(R.string.dialog_batal_tidak)) }
            },
        )
    }
}

@PreviewLightDark
@Composable
private fun FormPendaftaranPreview() {
    KatalogKursusTheme {
        FormPendaftaranScreen(
            state = FormUiState(kursus = previewKursus[2], nama = "Budi", email = "budi@", level = "Pemula"),
            actions = FormActions(),
        )
    }
}
