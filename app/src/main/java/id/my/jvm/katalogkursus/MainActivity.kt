package id.my.jvm.katalogkursus

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.repository.SettingRepository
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

    /** Sesi 4: tema dibaca dari DataStore (slide 15) — berubah langsung tanpa restart aplikasi. */
    @Inject
    lateinit var setting: SettingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val pengaturan by setting.pengaturan.collectAsStateWithLifecycle(initialValue = null)
            val gelap = when (pengaturan?.tema) {
                Tema.TERANG -> false
                Tema.GELAP -> true
                Tema.SISTEM, null -> isSystemInDarkTheme()
            }
            // Ikon status/navigation bar mengikuti tema pilihan pengguna, bukan hanya tema sistem.
            DisposableEffect(gelap) {
                val gaya = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap }
                enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
                onDispose {}
            }
            KatalogKursusTheme(darkTheme = gelap) {
                KatalogApp()
            }
        }
    }
}
