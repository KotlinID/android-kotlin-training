package id.my.jvm.katalogkursus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.presentation.KatalogApp
import id.my.jvm.katalogkursus.presentation.theme.KatalogKursusTheme
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 05.59
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Field injection dari Hilt. Sementara: langkah berikutnya memindahkan akses data ke ViewModel.
    @Inject
    lateinit var repository: KursusRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatalogKursusTheme {
                val daftarKursus by repository.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
                KatalogApp(daftarKursus = daftarKursus)
            }
        }
    }
}
