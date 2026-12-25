package id.my.jvm.katalogkursus.presentation.components

import id.my.jvm.katalogkursus.domain.model.Kursus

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

/** Contoh data khusus @Preview: Screen stateless cukup diberi data, tanpa ViewModel/repository. */
internal val previewKursus: List<Kursus> = listOf(
    Kursus(
        1, "Dasar Pemrograman Kotlin", "Kotlin", 24, "Pemula", 0, 0, 1250,
        "Mulai dari variabel, fungsi, null safety, hingga collection.",
    ),
    Kursus(
        2, "Kotlin Coroutines & Flow", "Kotlin", 18, "Menengah", 249_000, 399_000, 640,
        "Pelajari suspend function, structured concurrency, Flow, dan StateFlow.",
    ),
    Kursus(
        3, "Jetpack Compose untuk Pemula", "Android", 30, "Pemula", 199_000, 299_000, 980,
        "Bangun UI deklaratif dengan composable, modifier, layout, dan state.",
    ),
)
