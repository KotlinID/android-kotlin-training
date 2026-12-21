package id.my.jvm.katalogkursus.data

import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
class FakeKursusRepositoryTest {

    private val repo = FakeKursusRepository(FakeKursusRepository.DUMMY, latencyMs = 0)

    @Test
    fun `observe mengembalikan kursus berdasarkan id atau null`() = runTest {
        assertEquals("Room & DataStore", repo.observe(5).first()?.judul)
        assertNull(repo.observe(999).first())
    }

    @Test
    fun `toggleFavorit menambah lalu menghapus favorit`() = runTest {
        repo.toggleFavorit(3)
        assertEquals(setOf(3), repo.observeFavorit().first())
        repo.toggleFavorit(3)
        assertEquals(emptySet<Int>(), repo.observeFavorit().first())
    }
}
