package id.my.jvm.katalogkursus.presentation.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.components.previewKursus
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.20
 */

private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

fun namaValid(nama: String): Boolean = nama.trim().length >= 3
fun emailValid(email: String): Boolean = email.trim().matches(EMAIL_REGEX)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPendaftaranScreen(
    kursus: Kursus,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf("") }
    var setuju by rememberSaveable { mutableStateOf(false) }
    var dialogBatal by rememberSaveable { mutableStateOf(false) }

    val formValid = namaValid(nama) && emailValid(email) && level.isNotEmpty() && setuju
    val adaIsian = nama.isNotEmpty() || email.isNotEmpty() || level.isNotEmpty() || setuju

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanSukses = stringResource(R.string.pendaftaran_berhasil, kursus.judul)

    val mintaKembali = { if (adaIsian) dialogBatal = true else onKembali() }

    // Tombol back sistem: konfirmasi dulu bila form sudah diisi.
    BackHandler(enabled = adaIsian) { dialogBatal = true }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_form)) },
                navigationIcon = {
                    IconButton(onClick = mintaKembali) {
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
            Text(kursus.judul, style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(R.string.label_nama)) },
                isError = nama.isNotEmpty() && !namaValid(nama),
                supportingText = if (nama.isNotEmpty() && !namaValid(nama)) {
                    { Text(stringResource(R.string.error_nama)) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trim() },
                label = { Text(stringResource(R.string.label_email)) },
                isError = email.isNotEmpty() && !emailValid(email),
                supportingText = if (email.isNotEmpty() && !emailValid(email)) {
                    { Text(stringResource(R.string.error_email)) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.label_level), style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                Kursus.LEVEL.forEach { opsi ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = opsi == level, onClick = { level = opsi }, role = Role.RadioButton)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = opsi == level, onClick = null)
                        Text(opsi, Modifier.padding(start = 12.dp))
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = setuju, onValueChange = { setuju = it }, role = Role.Checkbox)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = setuju, onCheckedChange = null)
                Text(stringResource(R.string.label_setuju), Modifier.padding(start = 12.dp))
            }

            Button(
                onClick = { scope.launch { snackbar.showSnackbar(pesanSukses) } },
                enabled = formValid,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.tombol_daftar)) }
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
                    onKembali()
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
        FormPendaftaranScreen(kursus = previewKursus[2], onKembali = {})
    }
}
