package id.my.jvm.katalogkursus.presentation.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 09.10
 */

/**
 * Sesi 6 (slide 22–24): StateFlow diuji dengan Turbine, argumen navigasi lewat SavedStateHandle.
 * Route `Detail(kursusId)` dibaca dengan `toRoute()`, jadi cukup isi key `kursusId` di handle.
 *
 * - Robolectric: `toRoute()` men-decode argumen lewat `Bundle`, yang di JVM biasa hanya stub (selalu 0).
 * - StandardTestDispatcher: coroutine baru jalan saat Turbine menunggu item, jadi state awal
 *   `Loading` sempat teramati sebelum data tiba (dengan Unconfined, Loading langsung tertimpa).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DetailViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule(StandardTestDispatcher())

    private val repo = FakeKursusRepository(FakeKursusRepository.DUMMY, latencyMs = 0)

    private fun viewModel(kursusId: Int) =
        DetailViewModel(SavedStateHandle(mapOf("kursusId" to kursusId)), repo)

    @Test
    fun `id dari argumen navigasi menampilkan kursus yang cocok`() = runTest {
        // Given: kursus id=3 ada di data dummy
        val vm = viewModel(kursusId = 3)

        vm.uiState.test {
            // When: layar mulai mengamati → Then: Loading lalu Sukses
            assertEquals(DetailUiState.Loading, awaitItem())
            val sukses = awaitItem() as DetailUiState.Sukses
            assertEquals(3, sukses.kursus.id)
            assertEquals("Jetpack Compose untuk Pemula", sukses.kursus.judul)
            assertFalse(sukses.favorit)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `id yang tidak ada menghasilkan TidakDitemukan`() = runTest {
        val vm = viewModel(kursusId = 999)

        vm.uiState.test {
            assertEquals(DetailUiState.Loading, awaitItem())
            assertEquals(DetailUiState.TidakDitemukan, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggle favorit dua kali kembali ke semula`() = runTest {
        val vm = viewModel(kursusId = 1)

        vm.uiState.test {
            skipItems(1) // Loading
            assertFalse((awaitItem() as DetailUiState.Sukses).favorit)

            vm.onToggleFavorit()
            assertTrue((awaitItem() as DetailUiState.Sukses).favorit)

            vm.onToggleFavorit()
            assertFalse((awaitItem() as DetailUiState.Sukses).favorit)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
