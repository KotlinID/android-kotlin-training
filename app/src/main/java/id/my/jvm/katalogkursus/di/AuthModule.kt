package id.my.jvm.katalogkursus.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.auth.EncryptedTokenStore
import id.my.jvm.katalogkursus.data.auth.KeystoreTokenCrypto
import id.my.jvm.katalogkursus.data.auth.TokenCrypto
import id.my.jvm.katalogkursus.data.auth.TokenStore

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.22
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    /** Sesi 5: token terenkripsi (Keystore) di DataStore. Cukup binding ini yang berubah dari Sesi 3. */
    @Binds
    abstract fun bindTokenStore(impl: EncryptedTokenStore): TokenStore

    @Binds
    abstract fun bindTokenCrypto(impl: KeystoreTokenCrypto): TokenCrypto
}
