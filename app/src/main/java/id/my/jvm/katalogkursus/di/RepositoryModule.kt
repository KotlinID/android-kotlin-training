package id.my.jvm.katalogkursus.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.repository.ArtikelRepositoryImpl
import id.my.jvm.katalogkursus.data.repository.AuthRepositoryImpl
import id.my.jvm.katalogkursus.data.repository.FakeKursusRepository
import id.my.jvm.katalogkursus.domain.repository.ArtikelRepository
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import javax.inject.Singleton

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.10
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindKursusRepository(impl: FakeKursusRepository): KursusRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindArtikelRepository(impl: ArtikelRepositoryImpl): ArtikelRepository
}
