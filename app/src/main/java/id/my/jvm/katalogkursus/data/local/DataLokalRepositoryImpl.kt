package id.my.jvm.katalogkursus.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.domain.repository.DataLokalRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.30
 */
@Singleton
class DataLokalRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase,
    private val pengaturan: DataStore<Preferences>,
) : DataLokalRepository {

    override suspend fun hapusSemua() {
        withContext(Dispatchers.IO) {
            // clearAllTables() wajib di luar main thread; skema & versi database tetap, hanya isinya yang kosong.
            db.clearAllTables()
            context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        }
        pengaturan.edit { it.clear() }
        KatalogLog.berhasil("Data lokal", "Semua tabel, pengaturan & cache dihapus")
    }
}
