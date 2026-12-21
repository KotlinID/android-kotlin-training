package id.my.jvm.katalogkursus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import id.my.jvm.katalogkursus.data.DataKursus
import id.my.jvm.katalogkursus.ui.beranda.BerandaScreen
import id.my.jvm.katalogkursus.ui.detail.DetailKursusScreen
import id.my.jvm.katalogkursus.ui.form.FormPendaftaranScreen
import id.my.jvm.katalogkursus.ui.theme.KatalogKursusTheme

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
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatalogKursusTheme {
                // Sesi 1 belum memakai Navigation Compose: layar dipilih dari state sederhana.
                var kursusId by rememberSaveable { mutableStateOf<Int?>(null) }
                var bukaForm by rememberSaveable { mutableStateOf(false) }
                var favorit by rememberSaveable { mutableStateOf(listOf<Int>()) }
                val kursus = DataKursus.daftar.firstOrNull { it.id == kursusId }

                BackHandler(enabled = kursus != null) {
                    if (bukaForm) bukaForm = false else kursusId = null
                }
                when {
                    kursus == null -> BerandaScreen(
                        daftarKursus = DataKursus.daftar,
                        onKlikKursus = { kursusId = it.id },
                    )
                    bukaForm -> FormPendaftaranScreen(kursus = kursus, onKembali = { bukaForm = false })
                    else -> DetailKursusScreen(
                        kursus = kursus,
                        favorit = kursus.id in favorit,
                        onToggleFavorit = {
                            favorit = if (kursus.id in favorit) favorit - kursus.id else favorit + kursus.id
                        },
                        onDaftar = { bukaForm = true },
                        onKembali = { kursusId = null },
                    )
                }
            }
        }
    }
}
