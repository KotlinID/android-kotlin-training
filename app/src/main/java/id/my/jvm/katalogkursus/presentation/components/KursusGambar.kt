package id.my.jvm.katalogkursus.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import id.my.jvm.katalogkursus.R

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

/** Gambar kursus dari drawable (vector) di atas latar warna tema. */
@Composable
fun KursusGambar(
    @DrawableRes gambar: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(gambar),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
            modifier = Modifier.fillMaxSize(0.5f),
        )
    }
}

/** Ilustrasi (vector drawable) untuk tiap kategori kursus. */
@DrawableRes
fun gambarKategori(kategori: String): Int = when (kategori) {
    "Kotlin" -> R.drawable.ic_code
    "Android" -> R.drawable.ic_phone_android
    "UI/UX" -> R.drawable.ic_palette
    "Backend" -> R.drawable.ic_cloud
    else -> R.drawable.ic_school
}
