package id.my.jvm.katalogkursus.presentation

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.util.Consumer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import id.my.jvm.katalogkursus.R
import id.my.jvm.katalogkursus.data.notifikasi.DeepLink
import id.my.jvm.katalogkursus.presentation.artikel.ArtikelRoute
import id.my.jvm.katalogkursus.presentation.artikel.DetailArtikelRoute
import id.my.jvm.katalogkursus.presentation.beranda.BerandaRoute
import id.my.jvm.katalogkursus.presentation.detail.DetailRoute
import id.my.jvm.katalogkursus.presentation.form.FormPendaftaranRoute
import id.my.jvm.katalogkursus.presentation.grup.DetailGrupRoute
import id.my.jvm.katalogkursus.presentation.grup.GrupRoute
import id.my.jvm.katalogkursus.presentation.kontak.DaftarKontakRoute
import id.my.jvm.katalogkursus.presentation.kontak.DetailKontakRoute
import id.my.jvm.katalogkursus.presentation.kontak.FormKontakRoute
import id.my.jvm.katalogkursus.presentation.kontak.KONTAK_TERSIMPAN
import id.my.jvm.katalogkursus.presentation.login.LoginRoute
import id.my.jvm.katalogkursus.presentation.navigation.Beranda
import id.my.jvm.katalogkursus.presentation.navigation.DaftarArtikel
import id.my.jvm.katalogkursus.presentation.navigation.DaftarGrup
import id.my.jvm.katalogkursus.presentation.navigation.DaftarKontak
import id.my.jvm.katalogkursus.presentation.navigation.DaftarPeserta
import id.my.jvm.katalogkursus.presentation.navigation.Detail
import id.my.jvm.katalogkursus.presentation.navigation.DetailArtikel
import id.my.jvm.katalogkursus.presentation.navigation.DetailGrup
import id.my.jvm.katalogkursus.presentation.navigation.DetailKontak
import id.my.jvm.katalogkursus.presentation.navigation.FormKontak
import id.my.jvm.katalogkursus.presentation.navigation.FormPendaftaran
import id.my.jvm.katalogkursus.presentation.navigation.Login
import id.my.jvm.katalogkursus.presentation.navigation.Pengaturan
import id.my.jvm.katalogkursus.presentation.navigation.Profil
import id.my.jvm.katalogkursus.presentation.pengaturan.PengaturanRoute
import id.my.jvm.katalogkursus.presentation.peserta.PesertaRoute
import id.my.jvm.katalogkursus.presentation.profil.ProfilRoute
import kotlinx.coroutines.launch

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.13
 */

/** Tujuan utama di bottom bar. */
private enum class Tab(val route: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    BERANDA(Beranda, R.string.tab_beranda, R.drawable.ic_home),
    ARTIKEL(DaftarArtikel, R.string.tab_artikel, R.drawable.ic_article),
    KONTAK(DaftarKontak, R.string.tab_kontak, R.drawable.ic_contacts),
    PROFIL(Profil, R.string.tab_profil, R.drawable.ic_person),
}

@Composable
fun KatalogApp(
    modifier: Modifier = Modifier,
    nav: NavHostController = rememberNavController(),
    appViewModel: KatalogAppViewModel = hiltViewModel(),
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    // Belum login → mulai dari Login. Dihitung sekali agar graph tidak dibuat ulang saat status berubah.
    val startDestination: Any = remember { if (appViewModel.sudahLoginAwal) Beranda else Login }

    // Refresh token gagal (slide 59): satu Snackbar + kembali ke Login dengan back stack dibersihkan.
    LaunchedEffect(Unit) {
        appViewModel.sesiBerakhir.collect {
            nav.navigate(Login) { popUpTo(nav.graph.id) { inclusive = true } }
            snackbar.showSnackbar(resources.getString(R.string.sesi_berakhir))
        }
    }

    // Sesi 5 (slide 61): MainActivity singleTop → deep link baru (tap notifikasi saat app terbuka) datang
    // lewat onNewIntent. Deep link saat app dibuka dari nol ditangani NavHost sendiri lewat navDeepLink.
    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity, nav) {
        fun bukaDetail(intent: Intent) {
            val id = DeepLink.kursusId(intent) ?: return
            // Belum login: biarkan di Login, jangan buka Detail tanpa sesi.
            if (nav.currentDestination?.hasRoute(Login::class) == true) return
            nav.navigate(Detail(id)) { launchSingleTop = true }
        }
        // Notifikasi FCM yang ditampilkan sistem membawa kursus_id sebagai extra, bukan Uri: NavHost
        // tidak mengenalinya, jadi ditangani manual (cold start juga). Extra dibuang setelah dipakai
        // agar rotasi layar tidak membuka Detail lagi.
        activity?.intent?.takeIf { it.data == null && DeepLink.kursusId(it) != null }?.let {
            bukaDetail(it)
            it.removeExtra(DeepLink.EXTRA_KURSUS_ID)
        }
        val listener = Consumer<Intent> { bukaDetail(it) }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }

    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val tampilkanBottomBar = Tab.entries.any { destination?.hasRoute(it.route::class) == true }

    Scaffold(
        modifier = modifier,
        // Inset ditangani Scaffold di tiap layar; Scaffold luar hanya menyediakan bottom bar & Snackbar.
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tampilkanBottomBar) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hasRoute(tab.route::class) == true,
                            onClick = {
                                nav.navigate(tab.route) {
                                    // Beranda selalu menjadi dasar back stack setelah login.
                                    popUpTo<Beranda> { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable<Login> {
                LoginRoute(
                    onBerhasil = {
                        nav.navigate(Beranda) {
                            popUpTo<Login> { inclusive = true } // tombol Back tidak kembali ke Login
                        }
                    },
                )
            }
            composable<Beranda> {
                BerandaRoute(
                    onBukaDetail = { id -> nav.navigate(Detail(id)) },
                    onDaftar = { id -> nav.navigate(FormPendaftaran(id)) },
                    onLihatPeserta = { id -> nav.navigate(DaftarPeserta(id)) },
                )
            }
            composable<Detail>(
                deepLinks = listOf(
                    navDeepLink<Detail>(basePath = DeepLink.BASE_SKEMA),
                    navDeepLink<Detail>(basePath = DeepLink.BASE_WEB),
                ),
            ) {
                DetailRoute(
                    onDaftar = { id -> nav.navigate(FormPendaftaran(id)) },
                    onLihatPeserta = { id -> nav.navigate(DaftarPeserta(id)) },
                    onKembali = nav::navigateUp,
                )
            }
            composable<DaftarPeserta> {
                PesertaRoute(onKembali = nav::navigateUp)
            }
            composable<FormPendaftaran> {
                FormPendaftaranRoute(
                    onTerdaftar = { judul ->
                        scope.launch { snackbar.showSnackbar(resources.getString(R.string.pendaftaran_berhasil, judul)) }
                        // Kembali ke Beranda: buang Detail & Form dari back stack.
                        nav.navigate(Beranda) {
                            popUpTo<Beranda> { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onKembali = nav::navigateUp,
                )
            }
            composable<DaftarArtikel> {
                ArtikelRoute(onBukaArtikel = { id -> nav.navigate(DetailArtikel(id)) })
            }
            composable<DetailArtikel> {
                DetailArtikelRoute(onKembali = nav::navigateUp)
            }
            composable<Profil> {
                ProfilRoute(
                    onKlikKursus = { id -> nav.navigate(Detail(id)) },
                    onPengaturan = { nav.navigate(Pengaturan) },
                    onKeluar = { nav.navigate(Login) { popUpTo(nav.graph.id) { inclusive = true } } },
                )
            }
            composable<Pengaturan> {
                PengaturanRoute(onKembali = nav::navigateUp)
            }
            composable<DaftarKontak> { entry ->
                // remember: getStateFlow membuat objek baru tiap recomposition → effect pembacanya akan restart.
                val tersimpan = remember(entry) { entry.savedStateHandle.getStateFlow(KONTAK_TERSIMPAN, false) }
                DaftarKontakRoute(
                    onBuka = { id -> nav.navigate(DetailKontak(id)) },
                    onTambah = { nav.navigate(FormKontak()) },
                    onGrup = { nav.navigate(DaftarGrup) },
                    tersimpan = tersimpan,
                    onTersimpanDitampilkan = { entry.savedStateHandle[KONTAK_TERSIMPAN] = false },
                )
            }
            composable<DaftarGrup> {
                GrupRoute(onBuka = { id -> nav.navigate(DetailGrup(id)) }, onKembali = nav::navigateUp)
            }
            composable<DetailGrup> {
                DetailGrupRoute(onBukaKontak = { id -> nav.navigate(DetailKontak(id)) }, onKembali = nav::navigateUp)
            }
            composable<DetailKontak> {
                DetailKontakRoute(
                    onEdit = { id -> nav.navigate(FormKontak(id)) },
                    onKembali = nav::navigateUp,
                )
            }
            composable<FormKontak> {
                FormKontakRoute(
                    onSelesai = {
                        val sebelumnya = nav.previousBackStackEntry
                        if (sebelumnya?.destination?.hasRoute<DaftarKontak>() == true) {
                            sebelumnya.savedStateHandle[KONTAK_TERSIMPAN] = true
                        } else {
                            scope.launch { snackbar.showSnackbar(resources.getString(R.string.kontak_tersimpan)) }
                        }
                        nav.navigateUp()
                    },
                    onKembali = nav::navigateUp,
                )
            }
        }
    }
}
