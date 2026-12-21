package id.my.jvm.katalogkursus.presentation.beranda

import androidx.lifecycle.SavedStateHandle
import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.domain.model.Urutan
import id.my.jvm.katalogkursus.domain.usecase.GetKursusAktifUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * Date: 22/12/26
 * Time: 06.20
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BerandaViewModelTest {

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()): BerandaViewModel {
        val repo = FakeKursusRepository(FakeKursusRepository.DUMMY, latencyMs = 0)
        return BerandaViewModel(handle, repo, GetKursusAktifUseCase(repo))
    }

    /** uiState memakai WhileSubscribed: perlu pengamat aktif agar upstream berjalan. */
    private fun TestScope.amati(vm: BerandaViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state awal loading lalu berisi semua kursus`() = runTest {
        val vm = viewModel()
        assertTrue(vm.uiState.value.isLoading)
        amati(vm)
        assertFalse(vm.uiState.value.isLoading)
        assertEquals(FakeKursusRepository.DUMMY.size, vm.uiState.value.kursus.size)
    }

    @Test
    fun `memilih kategori memfilter daftar`() = runTest {
        val vm = viewModel()
        amati(vm)
        vm.onKategori("UI/UX")
        assertTrue(vm.uiState.value.kursus.all { it.kategori == "UI/UX" })
        assertEquals(2, vm.uiState.value.kursus.size)
    }

    @Test
    fun `menutup pencarian mengosongkan query`() = runTest {
        val vm = viewModel()
        amati(vm)
        vm.onToggleCari()
        vm.onQueryChange("kotlin")
        // "Dasar Pemrograman Kotlin", "Kotlin Coroutines & Flow", "Spring Boot dengan Kotlin"
        assertEquals(3, vm.uiState.value.kursus.size)
        vm.onToggleCari()
        assertEquals("", vm.uiState.value.query)
        assertEquals(FakeKursusRepository.DUMMY.size, vm.uiState.value.kursus.size)
    }

    @Test
    fun `filter dipulihkan dari SavedStateHandle (process death)`() = runTest {
        val handle = SavedStateHandle(
            mapOf(BerandaViewModel.KEY_KATEGORI to "Backend", BerandaViewModel.KEY_URUTAN to Urutan.TERMURAH.name),
        )
        val vm = viewModel(handle)
        amati(vm)
        assertEquals("Backend", vm.uiState.value.kategori)
        assertEquals(listOf(279_000L, 399_000L), vm.uiState.value.kursus.map { it.harga })
    }

    @Test
    fun `toggle favorit tercermin di state`() = runTest {
        val vm = viewModel()
        amati(vm)
        vm.onToggleFavorit(4)
        assertEquals(setOf(4), vm.uiState.value.favorit)
    }
}
