package id.my.jvm.katalogkursus.data.repository

import id.my.jvm.katalogkursus.data.auth.SesiManager
import id.my.jvm.katalogkursus.data.auth.Token
import id.my.jvm.katalogkursus.data.auth.TokenStore
import id.my.jvm.katalogkursus.data.perangkat.PerangkatSync
import id.my.jvm.katalogkursus.data.remote.api.AuthApi
import id.my.jvm.katalogkursus.data.remote.dto.LoginRequest
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Profil
import id.my.jvm.katalogkursus.domain.model.map
import id.my.jvm.katalogkursus.di.BaseUrl
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import okhttp3.HttpUrl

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

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
    sesiManager: SesiManager,
    private val perangkat: PerangkatSync,
    @BaseUrl private val baseUrl: HttpUrl,
) : AuthRepository {

    override val sudahLogin: Flow<Boolean> = tokenStore.sudahLogin
    override val sesiBerakhir: Flow<Unit> = sesiManager.kedaluwarsa

    override fun sudahLoginSekarang(): Boolean = tokenStore.accessToken() != null

    override suspend fun login(email: String, password: String): AppResult<Unit> =
        safeCall(TAG) { api.login(LoginRequest(email.trim(), password)) }
            .map {
                tokenStore.simpan(Token(it.accessToken, it.refreshToken))
                KatalogLog.berhasil(TAG, "Login berhasil, token disimpan")
                perangkat.jadwalkanKirim() // Sesi 5: daftarkan token push perangkat ini
            }

    override suspend fun logout() {
        perangkat.cabut() // Sesi 5: DELETE /perangkat selagi access token masih berlaku
        safeCall(TAG) { api.logout() } // boleh gagal: mencabut refresh token di server bila bisa
        tokenStore.hapus()
    }

    override suspend fun profil(): AppResult<Profil> =
        safeCall(TAG) { api.profil() }.map {
            // avatar_url dari server relatif ("profil/foto?v=..."), di-resolve terhadap base URL flavor.
            Profil(id = it.id, nama = it.nama, email = it.email, avatarUrl = it.avatarUrl?.let { u -> baseUrl.resolve(u)?.toString() })
        }

    private companion object {
        const val TAG = "Auth"
    }
}
