package id.my.jvm.katalogkursus.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.katalogkursus.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.23
 */

/** State tingkat aplikasi: status login awal & event sesi berakhir. */
@HiltViewModel
class KatalogAppViewModel @Inject constructor(auth: AuthRepository) : ViewModel() {
    val sudahLoginAwal: Boolean = auth.sudahLoginSekarang()
    val sesiBerakhir: Flow<Unit> = auth.sesiBerakhir
}
