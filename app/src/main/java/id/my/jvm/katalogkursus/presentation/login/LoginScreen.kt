package id.my.jvm.katalogkursus.presentation.login

import id.my.jvm.katalogkursus.presentation.components.TestTag
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.jvm.katalogkursus.BuildConfig
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.components.UiText
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.22
 */

@Composable
fun LoginRoute(
    onBerhasil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            onBerhasil()
            viewModel.onBerhasilDitangani()
        }
    }

    LoginScreen(
        state = state,
        onEmail = viewModel::onEmail,
        onPassword = viewModel::onPassword,
        onTogglePassword = viewModel::onTogglePassword,
        onMasuk = viewModel::onMasuk,
        tampilkanAkunLatihan = BuildConfig.MOCK_API,
        modifier = modifier,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onMasuk: () -> Unit,
    modifier: Modifier = Modifier,
    tampilkanAkunLatihan: Boolean = false,
) {
    Scaffold(modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(
                    painterResource(R.drawable.ic_school),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(48.dp),
                )
            }
            Text(stringResource(R.string.judul_login), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.subjudul_login),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val lebarForm = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmail,
                label = { Text(stringResource(R.string.label_email)) },
                isError = state.errorEmail != null,
                supportingText = state.errorEmail?.let { e -> { Text(e.asString()) } },
                singleLine = true,
                enabled = !state.memuat,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = lebarForm.testTag(TestTag.LOGIN_EMAIL),
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = onPassword,
                label = { Text(stringResource(R.string.label_password)) },
                isError = state.errorPassword != null,
                supportingText = state.errorPassword?.let { e -> { Text(e.asString()) } },
                singleLine = true,
                enabled = !state.memuat,
                visualTransformation = if (state.passwordTerlihat) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            painterResource(if (state.passwordTerlihat) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                            contentDescription = stringResource(
                                if (state.passwordTerlihat) R.string.cd_sembunyikan_password else R.string.cd_tampilkan_password,
                            ),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (state.bisaMasuk) onMasuk() }),
                modifier = lebarForm.testTag(TestTag.LOGIN_PASSWORD),
            )

            state.pesanError?.let {
                Text(it.asString(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = onMasuk,
                enabled = state.bisaMasuk,
                modifier = lebarForm.height(48.dp).testTag(TestTag.LOGIN_MASUK),
            ) {
                if (state.memuat) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.tombol_masuk))
                }
            }

            if (tampilkanAkunLatihan) {
                Text(
                    stringResource(R.string.info_akun_latihan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoginScreenPreview() {
    KatalogKursusTheme {
        LoginScreen(
            state = LoginUiState(email = "peserta@contoh.id", pesanError = UiText.Res(R.string.login_gagal)),
            onEmail = {},
            onPassword = {},
            onTogglePassword = {},
            onMasuk = {},
            tampilkanAkunLatihan = true,
        )
    }
}
