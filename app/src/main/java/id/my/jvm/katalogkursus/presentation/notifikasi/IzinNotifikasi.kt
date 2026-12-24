package id.my.jvm.katalogkursus.presentation.notifikasi

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import id.my.jvm.katalogkursus.R

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.24
 */

/**
 * Sesi 5 (slide 24, 25, 30, 33): izin POST_NOTIFICATIONS (Android 13+) diminta lewat kartu ajakan
 * di Beranda — pada saat yang bermakna, bukan dialog yang langsung muncul saat aplikasi dibuka.
 *
 * - Ditolak sekali → kartu menampilkan alasan (rationale) dan tombol minta lagi.
 * - Ditolak permanen (sistem tidak menampilkan dialog lagi) → tombol ke Pengaturan aplikasi.
 * - "Nanti" menyembunyikan kartu sampai aplikasi dibuka lagi. Aplikasi tetap berfungsi tanpa izin ini.
 */
@Composable
fun KartuIzinNotifikasi(modifier: Modifier = Modifier) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return // < Android 13: izin otomatis
    val context = LocalContext.current
    var diizinkan by rememberSaveable { mutableStateOf(context.izinNotifikasiDiberikan()) }
    var disembunyikan by rememberSaveable { mutableStateOf(false) }
    var pernahDitolak by rememberSaveable { mutableStateOf(false) }

    // Pengguna bisa mengubah izin dari Pengaturan lalu kembali: cek ulang setiap layar aktif.
    LifecycleResumeEffect(Unit) {
        diizinkan = context.izinNotifikasiDiberikan()
        onPauseOrDispose {}
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        diizinkan = ok
        if (!ok) pernahDitolak = true
    }
    if (diizinkan || disembunyikan) return

    val activity = context.cariActivity()
    val perluAlasan = activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
    // Sudah pernah ditolak tetapi sistem tidak mau menampilkan alasan lagi = "Don't ask again".
    val ditolakPermanen = pernahDitolak && !perluAlasan

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.izin_notif_judul), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    when {
                        ditolakPermanen -> R.string.izin_notif_ditolak_permanen
                        perluAlasan -> R.string.izin_notif_alasan
                        else -> R.string.izin_notif_isi
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { disembunyikan = true }) { Text(stringResource(R.string.tombol_nanti)) }
                if (ditolakPermanen) {
                    Button(onClick = { context.bukaPengaturanAplikasi() }) { Text(stringResource(R.string.tombol_buka_pengaturan)) }
                } else {
                    Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text(stringResource(R.string.tombol_izinkan_notifikasi))
                    }
                }
            }
        }
    }
}

fun Context.izinNotifikasiDiberikan(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/** Slide 33: setelah ditolak permanen, satu-satunya jalan adalah halaman info aplikasi. */
fun Context.bukaPengaturanAplikasi() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
