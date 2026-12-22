package id.my.jvm.katalogkursus.presentation.login

import androidx.lifecycle.SavedStateHandle
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Profil
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.presentation.components.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.41
 */

/** Repository palsu: ViewModel diuji tanpa Retrofit maupun server. */
private class FakeAuthRepository(var hasilLogin: AppResult<Unit> = AppResult.Ok(Unit)) : AuthRepository {
    var jumlahLogin = 0
    override val sudahLogin: Flow<Boolean> = flowOf(false)
    override val sesiBerakhir: Flow<Unit> = emptyFlow()
    override fun sudahLoginSekarang() = false
    override suspend fun login(email: String, password: String): AppResult<Unit> {
        jumlahLogin++
        return hasilLogin
    }
    override suspend fun logout() = Unit
    override suspend fun profil(): AppResult<Profil> = AppResult.Err(AppError.LAIN)
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val repo = FakeAuthRepository()
    private fun viewModel() = LoginViewModel(SavedStateHandle(), repo)

    private fun LoginViewModel.isi(email: String, password: String) {
        onEmail(email)
        onPassword(password)
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `input tidak valid tidak mengirim request`() = runTest {
        val vm = viewModel()
        vm.isi("", "123")
        vm.onMasuk()

        assertEquals(UiText.Res(R.string.error_email_wajib), vm.uiState.value.errorEmail)
        assertEquals(UiText.Res(R.string.error_password_min), vm.uiState.value.errorPassword)
        assertEquals(0, repo.jumlahLogin)
    }

    @Test
    fun `login sukses menandai berhasil dan mengosongkan password`() = runTest {
        val vm = viewModel()
        vm.isi("peserta@contoh.id", "rahasia123")
        vm.onMasuk()

        assertTrue(vm.uiState.value.berhasil)
        assertEquals("", vm.uiState.value.password)
        assertFalse(vm.uiState.value.memuat)
    }

    @Test
    fun `401 ditampilkan sebagai email atau password salah`() = runTest {
        repo.hasilLogin = AppResult.Err(AppError.TIDAK_BERWENANG)
        val vm = viewModel()
        vm.isi("peserta@contoh.id", "salahsalah")
        vm.onMasuk()

        assertEquals(UiText.Res(R.string.login_gagal), vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.berhasil)
    }

    @Test
    fun `error 422 dipetakan ke field email`() = runTest {
        repo.hasilLogin = AppResult.Err(AppError.DATA_TIDAK_VALID, fields = mapOf("email" to "Email belum terdaftar"))
        val vm = viewModel()
        vm.isi("baru@contoh.id", "rahasia123")
        vm.onMasuk()

        assertEquals(UiText.Dinamis("Email belum terdaftar"), vm.uiState.value.errorEmail)
        assertNull(vm.uiState.value.pesanError)
    }

    @Test
    fun `error jaringan memakai pesan ramah`() = runTest {
        repo.hasilLogin = AppResult.Err(AppError.JARINGAN)
        val vm = viewModel()
        vm.isi("peserta@contoh.id", "rahasia123")
        vm.onMasuk()

        assertEquals(UiText.Res(R.string.error_jaringan), vm.uiState.value.pesanError)
    }
}
