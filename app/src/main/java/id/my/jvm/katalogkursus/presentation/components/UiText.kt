package id.my.jvm.katalogkursus.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.19
 */

/** Teks untuk UI: dari string resource, atau teks dinamis dari server (mis. error per field 422). */
sealed interface UiText {
    data class Res(@param:StringRes val id: Int) : UiText
    data class Dinamis(val teks: String) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Res -> stringResource(id)
        is Dinamis -> teks
    }
}
