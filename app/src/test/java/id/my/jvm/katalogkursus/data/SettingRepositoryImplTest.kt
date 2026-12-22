package id.my.jvm.katalogkursus.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.my.jvm.katalogkursus.data.setting.SettingRepositoryImpl
import id.my.jvm.katalogkursus.domain.model.Pengaturan
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.49
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingRepositoryImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun repo(scope: TestScope, file: File = folder.newFile("uji.preferences_pb").also { it.delete() }) =
        SettingRepositoryImpl(
            PreferenceDataStoreFactory.create(scope = scope.backgroundScope, produceFile = { file }),
        )

    @Test
    fun `nilai bawaan saat file belum ada`() = runTest(UnconfinedTestDispatcher()) {
        assertEquals(Pengaturan(), repo(this).pengaturan.first())
    }

    @Test
    fun `tema dan urutan tersimpan lalu terbaca kembali`() = runTest(UnconfinedTestDispatcher()) {
        val repo = repo(this)
        repo.setTema(Tema.GELAP)
        repo.setUrutanKontak(UrutanKontak.TERBARU)
        assertEquals(Pengaturan(Tema.GELAP, UrutanKontak.TERBARU), repo.pengaturan.first())
    }
}
