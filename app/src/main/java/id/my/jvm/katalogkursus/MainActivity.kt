package id.my.jvm.katalogkursus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.my.jvm.katalogkursus.data.DataKursus
import id.my.jvm.katalogkursus.ui.beranda.BerandaScreen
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
                BerandaScreen(daftarKursus = DataKursus.daftar, onKlikKursus = {})
            }
        }
    }
}
