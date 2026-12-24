package id.my.jvm.katalogkursus.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.48
 */
/**
 * Satu instance DataStore per file untuk seluruh aplikasi (@Singleton). Dua instance untuk file yang sama
 * membuat DataStore melempar "There are multiple DataStores active for the same file" (slide 99).
 * Lokasi file: /data/data/<package>/files/datastore/pengaturan.preferences_pb (slide 18).
 */
@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    const val NAMA_FILE = "pengaturan"

    @Provides
    @Singleton
    fun providePengaturanDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            // File rusak (mis. terpotong saat baterai habis) diganti dengan data kosong, bukan crash.
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile(NAMA_FILE) },
        )

    /**
     * Sesi 5: DataStore terpisah untuk token terenkripsi. File terpisah agar bisa dikecualikan dari backup
     * dan "hapus pengaturan" tidak ikut menghapus sesi. File rusak → kosong → dianggap logout.
     */
    @Provides
    @Singleton
    @SesiStore
    fun provideSesiDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile(NAMA_FILE_SESI) },
        )

    const val NAMA_FILE_SESI = "sesi"
}
