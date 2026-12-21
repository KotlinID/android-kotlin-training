package id.my.jvm.katalogkursus.domain

import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.domain.model.FilterKursus
import id.my.jvm.katalogkursus.domain.model.Urutan
import id.my.jvm.katalogkursus.domain.usecase.GetKursusAktifUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
class GetKursusAktifUseCaseTest {

    private val getKursusAktif = GetKursusAktifUseCase(FakeKursusRepository(FakeKursusRepository.DUMMY, latencyMs = 0))

    @Test
    fun `tanpa filter menampilkan semua kursus urut judul`() = runTest {
        val hasil = getKursusAktif(flowOf(FilterKursus())).first()
        assertEquals(FakeKursusRepository.DUMMY.size, hasil.size)
        assertEquals(hasil.map { it.judul }.sorted(), hasil.map { it.judul })
    }

    @Test
    fun `filter kategori dan query digabung`() = runTest {
        val hasil = getKursusAktif(flowOf(FilterKursus(kategori = "Kotlin", query = "flow"))).first()
        assertEquals(listOf("Kotlin Coroutines & Flow"), hasil.map { it.judul })
    }

    @Test
    fun `urutan termurah menaruh kursus gratis di depan`() = runTest {
        val hasil = getKursusAktif(flowOf(FilterKursus(urutan = Urutan.TERMURAH))).first()
        assertTrue(hasil.first().gratis)
        assertEquals(hasil.map { it.harga }.sorted(), hasil.map { it.harga })
    }
}
