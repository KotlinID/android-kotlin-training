package id.my.jvm.katalogkursus.presentation.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.presentation.components.TestTag
import id.my.jvm.katalogkursus.presentation.components.UiText
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.45
 */

/**
 * Sesi 6 (slide 29–32): Compose UI test untuk satu layar, tanpa ViewModel & Hilt.
 * State di-hoist ke test, jadi setiap aksi pengguna bisa diperiksa efeknya:
 * finder (`onNodeWithTag/Text`) → aksi (`performTextInput/Click`) → assertion (`assertIsEnabled`, ...).
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var state by mutableStateOf(LoginUiState())
    private var jumlahMasuk = 0

    private fun tampilkan(awal: LoginUiState = LoginUiState()) {
        state = awal
        compose.setContent {
            KatalogKursusTheme {
                LoginScreen(
                    state = state,
                    onEmail = { state = state.copy(email = it) },
                    onPassword = { state = state.copy(password = it) },
                    onTogglePassword = { state = state.copy(passwordTerlihat = !state.passwordTerlihat) },
                    onMasuk = { jumlahMasuk++ },
                )
            }
        }
    }

    private fun teksTampil(teks: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(teks))

    @Test
    fun tombolMasukNonaktifSampaiEmailDanPasswordDiisi() {
        tampilkan()
        compose.onNodeWithTag(TestTag.LOGIN_MASUK).assertIsNotEnabled()

        compose.onNodeWithTag(TestTag.LOGIN_EMAIL).performTextInput("peserta@contoh.id")
        compose.onNodeWithTag(TestTag.LOGIN_MASUK).assertIsNotEnabled()

        compose.onNodeWithTag(TestTag.LOGIN_PASSWORD).performTextInput("rahasia123")
        compose.onNodeWithTag(TestTag.LOGIN_MASUK).assertIsEnabled().performClick()

        assertEquals(1, jumlahMasuk)
        assertEquals("peserta@contoh.id", state.email)
    }

    @Test
    fun passwordTersamarDanBisaDitampilkan() {
        tampilkan(LoginUiState(password = "rahasia123"))
        // PasswordVisualTransformation: yang tampil (EditableText) berupa titik, bukan password asli.
        compose.onNodeWithTag(TestTag.LOGIN_PASSWORD).assert(teksTampil("•".repeat(10)))

        compose.onNodeWithContentDescription(context.getString(R.string.cd_tampilkan_password)).performClick()

        compose.onNodeWithTag(TestTag.LOGIN_PASSWORD).assert(teksTampil("rahasia123"))
        compose.onNodeWithContentDescription(context.getString(R.string.cd_sembunyikan_password)).assertIsDisplayed()
    }

    @Test
    fun pesanErrorDariServerDitampilkan() {
        tampilkan(LoginUiState(email = "peserta@contoh.id", pesanError = UiText.Res(R.string.login_gagal)))

        compose.onNodeWithText(context.getString(R.string.login_gagal)).assertIsDisplayed()
    }
}
