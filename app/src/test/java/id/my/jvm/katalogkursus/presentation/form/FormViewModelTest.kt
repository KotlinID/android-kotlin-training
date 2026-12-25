package id.my.jvm.katalogkursus.presentation.form

import androidx.lifecycle.SavedStateHandle
import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.monitoring.AnalyticsTracker
import id.my.jvm.katalogkursus.domain.monitoring.Event
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.domain.usecase.DaftarKursusUseCase
import id.my.jvm.katalogkursus.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
 * Sesi 6 (slide 14–17): MockK untuk dependency yang perilakunya ingin diatur & diverifikasi.
 * - `every` / `coEvery`: atur nilai kembali (fungsi biasa / suspend).
 * - `coVerify(exactly = n)`: pastikan request dikirim (atau tidak dikirim).
 * - `slot`: tangkap argumen untuk diperiksa.
 * - `relaxed = true`: mock yang tidak perlu diatur (analytics), semua fungsi Unit diterima.
 *
 * Robolectric hanya karena `toRoute()` di ViewModel butuh `Bundle` asli.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class FormViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val kursus = FakeKursusRepository.DUMMY.first { it.id == 2 }
    private val repo = mockk<KursusRepository> {
        every { observe(2) } returns flowOf(kursus)
    }
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)

    private fun viewModel() = FormViewModel(
        handle = SavedStateHandle(mapOf("kursusId" to 2)),
        repository = repo,
        daftarKursus = DaftarKursusUseCase(repo),
        analytics = analytics,
    )

    /** uiState memakai WhileSubscribed: perlu pengamat agar status ikut tergabung. */
    private fun TestScope.amati(vm: FormViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    private fun FormViewModel.isiValid() {
        onNama("  Budi Santoso ")
        onEmail(" budi@contoh.id ")
        onLevel("Menengah")
        onSetuju(true)
    }

    @Test
    fun `form valid mengirim data yang sudah di-trim lalu terdaftar`() = runTest {
        val dikirim = slot<Pendaftaran>()
        coEvery { repo.daftar(capture(dikirim)) } returns AppResult.Ok(Unit)
        val vm = viewModel()
        amati(vm)

        vm.isiValid()
        vm.daftar()

        coVerify(exactly = 1) { repo.daftar(any()) }
        assertEquals(Pendaftaran(2, "Budi Santoso", "budi@contoh.id", "Menengah"), dikirim.captured)
        assertTrue(vm.uiState.value.terdaftar)
        assertFalse(vm.uiState.value.mengirim)
    }

    @Test
    fun `analytics hanya mencatat id kursus dan level tanpa data pribadi`() = runTest {
        coEvery { repo.daftar(any()) } returns AppResult.Ok(Unit)
        val vm = viewModel()
        amati(vm)

        vm.isiValid()
        vm.daftar()

        verify(exactly = 1) {
            analytics.event(Event.DAFTAR_KURSUS, mapOf("kursus_id" to 2, "level" to "Menengah"))
        }
    }

    @Test
    fun `belum menyetujui syarat tidak mengirim request`() = runTest {
        val vm = viewModel()
        amati(vm)

        vm.isiValid()
        vm.onSetuju(false)
        vm.daftar()

        coVerify(exactly = 0) { repo.daftar(any()) }
        assertFalse(vm.uiState.value.terdaftar)
    }

    @Test
    fun `error dari server ditampilkan dan analytics tidak dicatat`() = runTest {
        coEvery { repo.daftar(any()) } returns AppResult.Err(AppError.SUDAH_TERDAFTAR)
        val vm = viewModel()
        amati(vm)

        vm.isiValid()
        vm.daftar()

        assertNotNull(vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.terdaftar)
        verify(exactly = 0) { analytics.event(any(), any()) }

        vm.onErrorDitampilkan()
        assertEquals(null, vm.uiState.value.pesanError)
    }
}
