package id.my.jvm.katalogkursus.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.my.jvm.katalogkursus.data.util.ConnectivityNetworkMonitor
import id.my.jvm.katalogkursus.domain.network.NetworkMonitor

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.18
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class MonitorModule {

    @Binds
    abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor
}
