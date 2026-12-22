package id.my.jvm.katalogkursus.presentation.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.domain.validation.ValidasiLogin
import id.my.jvm.katalogkursus.presentation.components.UiText
import id.my.jvm.katalogkursus.presentation.components.pesanRes
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.20
 */

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordTerlihat: Boolean = false,
    val errorEmail: UiText? = null,
    val errorPassword: UiText? = null,
    /** Error umum di bawah tombol (kredensial salah, jaringan, server). */
    val pesanError: UiText? = null,
    val memuat: Boolean = false,
    /** Event sekali jalan: navigasi ke Beranda lalu direset. */
    val berhasil: Boolean = false,
) {
    val bisaMasuk: Boolean get() = email.isNotBlank() && password.isNotEmpty() && !memuat
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    private val auth: AuthRepository,
) : ViewModel() {

    // Email bertahan saat rotasi/process death; password sengaja tidak disimpan.
    private val _uiState = MutableStateFlow(LoginUiState(email = handle[KEY_EMAIL] ?: ""))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmail(email: String) {
        handle[KEY_EMAIL] = email
        _uiState.update { it.copy(email = email, errorEmail = null, pesanError = null) }
    }

    fun onPassword(password: String) {
        _uiState.update { it.copy(password = password, errorPassword = null, pesanError = null) }
    }

    fun onTogglePassword() {
        _uiState.update { it.copy(passwordTerlihat = !it.passwordTerlihat) }
    }

    fun onMasuk() {
        val s = _uiState.value
        if (s.memuat) return // cegah request ganda

        val errorEmail = when {
            s.email.isBlank() -> UiText.Res(R.string.error_email_wajib)
            !ValidasiLogin.emailValid(s.email) -> UiText.Res(R.string.error_email)
            else -> null
        }
        val errorPassword = if (ValidasiLogin.passwordValid(s.password)) null else UiText.Res(R.string.error_password_min)
        if (errorEmail != null || errorPassword != null) {
            _uiState.update { it.copy(errorEmail = errorEmail, errorPassword = errorPassword) }
            return
        }

        _uiState.update { it.copy(memuat = true, pesanError = null) }
        viewModelScope.launch {
            when (val hasil = auth.login(s.email, s.password)) {
                is AppResult.Ok -> _uiState.update { it.copy(memuat = false, password = "", berhasil = true) }
                is AppResult.Err -> _uiState.update {
                    it.copy(
                        memuat = false,
                        // 422: pesan validasi per field dari server ditampilkan di TextField terkait.
                        errorEmail = hasil.fields["email"]?.let(UiText::Dinamis),
                        errorPassword = hasil.fields["password"]?.let(UiText::Dinamis),
                        pesanError = when {
                            hasil.fields.isNotEmpty() -> null
                            hasil.error == AppError.TIDAK_BERWENANG -> UiText.Res(R.string.login_gagal)
                            else -> UiText.Res(hasil.error.pesanRes())
                        },
                    )
                }
            }
        }
    }

    fun onBerhasilDitangani() {
        _uiState.update { it.copy(berhasil = false) }
    }

    companion object {
        internal const val KEY_EMAIL = "email"
    }
}
