package id.my.jvm.katalogkursus.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.local.AppDatabase
import id.my.jvm.katalogkursus.data.local.SEMUA_MIGRASI
import id.my.jvm.katalogkursus.data.local.dao.GrupDao
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.dao.KursusDao
import id.my.jvm.katalogkursus.data.local.dao.SinkronMetaDao
import javax.inject.Singleton

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.52
 */
/**
 * Satu instance database untuk seluruh aplikasi (slide 37). Membuka RoomDatabase itu mahal,
 * dan dua instance ke file yang sama bisa saling menimpa data.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAMA)
            .addMigrations(*SEMUA_MIGRASI)
            // Tanpa fallbackToDestructiveMigration: versi naik tanpa migrasi = crash saat development,
            // bukan data pengguna yang terhapus diam-diam (slide 45).
            .build()

    @Provides
    fun provideKontakDao(db: AppDatabase): KontakDao = db.kontakDao()

    @Provides
    fun provideGrupDao(db: AppDatabase): GrupDao = db.grupDao()

    @Provides
    fun provideKursusDao(db: AppDatabase): KursusDao = db.kursusDao()

    @Provides
    fun provideSinkronMetaDao(db: AppDatabase): SinkronMetaDao = db.sinkronMetaDao()
}
