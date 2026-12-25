import com.google.firebase.appdistribution.gradle.AppDistributionExtension
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    // Sesi 6 (slide 38): code coverage unit test
    alias(libs.plugins.kover)
    // Sesi 6 (slide 65): format & gaya kode Kotlin
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

// Sesi 5 (slide 51): plugin Firebase butuh app/google-services.json dari Firebase Console.
// File itu tidak di-commit (repo publik, lihat .gitignore) → plugin hanya diterapkan bila file ada,
// sehingga project tetap bisa di-build tanpa Firebase (Analytics/Crashlytics/FCM jadi no-op).
val firebaseAktif = file("google-services.json").exists()
if (firebaseAktif) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
    apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
    apply(plugin = libs.plugins.firebase.appdistribution.get().pluginId)
} else {
    logger.lifecycle("google-services.json tidak ada: build tanpa Firebase (lihat README › Integrasi Firebase)")
}

// Sesi 6 (slide 75): kredensial signing release dibaca dari keystore.properties (lokal, TIDAK di-commit)
// atau environment variable (CI): KS_FILE, KS_PASS, KS_ALIAS, KEY_PASS. Tanpa kredensial → release tidak di-sign.
val keystoreProps = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

fun kredensial(kunci: String, env: String): String? = keystoreProps.getProperty(kunci) ?: providers.environmentVariable(env).orNull

val ksFile = kredensial("storeFile", "KS_FILE")

// Sesi 6 (slide 80–81): versionName mengikuti Semantic Versioning; versionCode diturunkan darinya
// (major*10000 + minor*100 + patch) atau diambil dari nomor build CI (BUILD_NUMBER) bila ada.
val versiAplikasi = "1.6.0"
val kodeVersi = providers.environmentVariable("BUILD_NUMBER").map(String::toInt).orNull
    ?: versiAplikasi.split(".").map(String::toInt).let { (major, minor, patch) -> major * 10000 + minor * 100 + patch }

// Sesi 6: classpath terpisah hanya untuk mengambil jar byte-buddy-agent milik MockK (lihat testOptions).
val mockkAgent: Configuration = configurations.create("mockkAgent")

android {
    namespace = "id.my.jvm.katalogkursus"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "id.my.jvm.katalogkursus"
        minSdk = 24
        targetSdk = 37
        versionCode = kodeVersi
        versionName = versiAplikasi

        // Sesi 6 (slide 37): runner yang mengganti Application dengan HiltTestApplication saat instrumented test.
        testInstrumentationRunner = "id.my.jvm.katalogkursus.HiltTestRunner"
    }

    // Satu codebase, dua environment. Build variant = flavor × build type (devDebug, prodRelease, ...).
    // Flavor dev: server tiruan di dalam aplikasi (bawaan) atau backend Ktor sungguhan
    // (github.com/KotlinID/android-kotlin-training-api), dipilih tanpa mengedit file ini:
    //   ./gradlew installDevDebug -Pkatalog.mockApi=false
    //   ./gradlew installDevDebug -Pkatalog.mockApi=false -Pkatalog.baseUrl=http://localhost:8080/  (HP + adb reverse)
    //   ./gradlew installDevDebug -Pkatalog.mockApi=false -Pkatalog.baseUrl=https://training.jvm.my.id/  (API asli)
    // Flavor prod selalu memakai API asli https://training.jvm.my.id/ (./gradlew installProdDebug).
    val mockApi = providers.gradleProperty("katalog.mockApi").orElse("true").get().toBoolean()
    val devBaseUrl = providers.gradleProperty("katalog.baseUrl").orElse("http://10.0.2.2:8080/").get()
    require(devBaseUrl.endsWith("/")) { "katalog.baseUrl harus diakhiri \"/\" (Retrofit)" }

    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            // Backend lokal di laptop: dari emulator, localhost laptop = 10.0.2.2 (slide 17).
            buildConfigField("String", "BASE_URL", "\"$devBaseUrl\"")
            // true = pakai server tiruan (MockWebServer) di dalam aplikasi; false = backend sungguhan di BASE_URL.
            buildConfigField("boolean", "MOCK_API", "$mockApi")
            buildConfigField("String", "ENV_LABEL", "\"DEV\"")
            resValue("string", "app_name", "Kursus DEV")
        }
        create("prod") {
            dimension = "env"
            // API asli: backend Ktor di server dev (github.com/KotlinID/android-kotlin-training-api).
            buildConfigField("String", "BASE_URL", "\"https://training.jvm.my.id/\"")
            buildConfigField("boolean", "MOCK_API", "false")
            buildConfigField("String", "ENV_LABEL", "\"\"")
            resValue("string", "app_name", "Katalog Kursus")
        }
    }

    signingConfigs {
        if (ksFile != null) {
            create("release") {
                storeFile = rootProject.file(ksFile)
                storePassword = kredensial("storePassword", "KS_PASS")
                keyAlias = kredensial("keyAlias", "KS_ALIAS")
                keyPassword = kredensial("keyPassword", "KEY_PASS")
            }
        }
    }

    buildTypes {
        release {
            // Sesi 6 (slide 76–77): R8 — shrink, obfuscate & optimize kode + buang resource tak terpakai.
            optimization {
                enable = true
                // Tanpa packageScope: R8 memproses SELURUH kode (aplikasi + library), bukan hanya androidx/kotlin.
                keepRules {
                    files.add(file("proguard-rules.pro"))
                }
            }
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // java.time (Instant, DateTimeFormatter) untuk minSdk < 26 (slide 27).
        isCoreLibraryDesugaringEnabled = true
    }
    testOptions {
        // android.util.Log di data layer mengembalikan nilai default saat unit test JVM.
        unitTests.isReturnDefaultValues = true
        // Sesi 4: Robolectric (test DAO & migrasi Room di JVM) butuh resource & asset Android.
        unitTests.isIncludeAndroidResources = true
        // Sesi 6: MockK butuh Java agent (ByteBuddy). Attach saat runtime diblokir/tidak stabil di JDK 21+,
        // jadi agent dimuat sejak JVM test start lewat -javaagent (versi mengikuti dependency MockK).
        unitTests.all { test ->
            test.jvmArgs("-javaagent:" + mockkAgent.files.first { it.name.startsWith("byte-buddy-agent") }.path)
        }
    }
    // Skema Room (schemas/*.json) dibaca MigrationTestHelper dari assets (slide 43). Robolectric memakai
    // assets varian aplikasi, bukan source set test → tambahkan hanya ke build type debug, tidak ikut release.
    sourceSets.getByName("debug").assets.directories.add("$projectDir/schemas")
    // Sesi 6 (slide 62–63): Android Lint. Isu lama dicatat di lint-baseline.xml (./gradlew updateLintBaseline),
    // sehingga build/CI hanya gagal untuk isu BARU. Laporan: app/build/reports/lint-results-<variant>.html
    lint {
        abortOnError = true
        warningsAsErrors = false
        checkReleaseBuilds = true
        checkDependencies = false
        baseline = file("lint-baseline.xml")
        // Teks UI wajib di strings.xml (siap terjemahan), dan aksesibilitas gambar diperlakukan sebagai error.
        error += listOf("HardcodedText", "ContentDescription")
        htmlReport = true
        xmlReport = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

// Sesi 6 (slide 38–39): coverage unit test dengan Kover.
//   ./gradlew koverHtmlReportDevDebug   → app/build/reports/kover/htmlDevDebug/index.html
//   ./gradlew koverVerifyDevDebug       → gagal bila coverage di bawah batas minimum
// Yang dihitung: logika (domain, data, ViewModel). UI Compose diuji lewat instrumented test (androidTest),
// jadi fungsi @Composable dan kode hasil generate (Hilt, Room, serialization) dikecualikan.
kover {
    currentProject {
        instrumentation {
            // Kelas yang di-mock MockK (retransform) tidak boleh ikut diinstrumentasi agent Kover: dua agent
            // mengubah kelas yang sama → "class redefinition failed". Di test Robolectric, kelas library
            // (mis. kotlinx Flow) ikut dimuat ulang, jadi library juga dikecualikan. Interface domain tanpa logika.
            excludedClasses.addAll(
                "kotlin.*",
                "kotlinx.*",
                "id.my.jvm.katalogkursus.domain.repository.*",
                "id.my.jvm.katalogkursus.domain.monitoring.*",
            )
        }
    }
    reports {
        filters {
            excludes {
                classes(
                    "*Hilt_*", "*_Factory", "*_Factory\$*", "*_HiltModules*", "*_MembersInjector", "*_GeneratedInjector",
                    "dagger.hilt.internal.*", "hilt_aggregated_deps.*", "*_Impl", "*_Impl\$*", "*\$\$serializer",
                    "*.BuildConfig", "*.R", "*.R\$*", "*.ComposableSingletons*",
                    "id.my.jvm.katalogkursus.di.*", "id.my.jvm.katalogkursus.presentation.theme.*",
                    // server tiruan flavor dev: alat bantu latihan, bukan logika aplikasi
                    "id.my.jvm.katalogkursus.data.remote.mock.*",
                    "id.my.jvm.katalogkursus.App", "id.my.jvm.katalogkursus.MainActivity",
                )
                annotatedBy("androidx.compose.runtime.Composable", "androidx.compose.ui.tooling.preview.Preview")
            }
        }
        verify {
            // Batas bawah keseluruhan: mencegah coverage turun diam-diam saat fitur baru ditambah tanpa test.
            rule("Coverage minimum") {
                minBound(50)
            }
        }
    }
}

// Sesi 4: Room meng-export skema setiap versi database ke app/schemas (wajib di-commit, slide 44).
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // Hilt 2.61 membawa kotlin-metadata-jvm lama; samakan dengan versi Kotlin agar metadata 2.5 terbaca.
    ksp(libs.kotlin.metadata.jvm)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    // Sesi 3: Networking & REST API
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    // Sesi 4: Local Database & Data Persistence
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    // Sesi 5: Third-party SDK — Firebase (versi dari BoM, slide 8)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.kotlinx.coroutines.play.services) // Task.await() untuk token FCM

    // Sesi 5: WorkManager + Hilt (@HiltWorker)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // Sesi 5: foto profil (Coil 3 memakai OkHttp aplikasi, ExifInterface untuk orientasi foto)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.exifinterface)
    // Server tiruan di dalam aplikasi hanya untuk flavor dev (BuildConfig.MOCK_API).
    "devImplementation"(libs.okhttp.mockwebserver)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.androidx.paging.testing)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.work.testing)
    // Sesi 6: MockK (mock/verify/slot) & Turbine (uji Flow/StateFlow)
    testImplementation(libs.mockk)
    mockkAgent(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Sesi 6: instrumented test di emulator — Hilt testing (modul pengganti) & WorkManager versi test
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    kspAndroidTest(libs.kotlin.metadata.jvm)
    androidTestImplementation(libs.androidx.work.testing)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Sesi 6 (slide 60–61): deteksi memory leak otomatis, hanya di build debug (tanpa kode inisialisasi).
    debugImplementation(libs.leakcanary.android)
}

// Sesi 5: Firebase App Distribution (slide 104–106) — bagikan APK ke penguji sebelum rilis ke Play.
// Hanya aktif bila google-services.json ada. Contoh upload build yang mengarah ke API asli:
//   ./gradlew assembleProdDebug appDistributionUploadProdDebug
//   ./gradlew assembleProdDebug appDistributionUploadProdDebug -Pkatalog.penguji=peserta-training -Pkatalog.catatanRilis="..."
// Autentikasi TIDAK disimpan di repo: login sekali dengan Firebase CLI (`firebase login`) di laptop,
// atau di CI set GOOGLE_APPLICATION_CREDENTIALS ke file JSON service account (role Firebase App Distribution Admin).
// Sesi 6: varian release sudah bisa di-sign (signingConfigs di atas), jadi build yang mirip rilis Play juga bisa dibagikan:
//   ./gradlew assembleProdRelease appDistributionUploadProdRelease   (dipakai .github/workflows/release.yml)
if (firebaseAktif) {
    // Opsional: -Pkatalog.penguji=peserta-training → undangan email terkirim ke anggota grup itu.
    // Tanpa property ini build hanya diunggah; penguji ditambahkan dari Console › App Distribution.
    val grupPenguji = providers.gradleProperty("katalog.penguji").orNull
    val catatanRilis = providers.gradleProperty("katalog.catatanRilis")
        .orElse("Katalog Kursus ${android.defaultConfig.versionName}").get()
    android.productFlavors.configureEach {
        (this as ExtensionAware).extensions.configure<AppDistributionExtension> {
            artifactType = "APK"
            releaseNotes = catatanRilis
            // Nama grup (alias), bukan email: daftar email penguji dikelola di Firebase Console, tidak masuk repo publik.
            if (grupPenguji != null) groups = grupPenguji
        }
    }
}

// Sesi 6 (slide 65): ktlint memeriksa gaya kode (aturan di .editorconfig).
//   ./gradlew ktlintCheck    → laporan di app/build/reports/ktlint/
//   ./gradlew ktlintFormat   → perbaiki otomatis yang bisa diperbaiki
ktlint {
    version.set(libs.versions.ktlint)
    android.set(true)
    filter {
        exclude { it.file.path.contains("/build/") }
    }
}

// Sesi 6 (slide 65): detekt — analisis statis Kotlin (kompleksitas, code smell, potensi bug).
//   ./gradlew detekt   → laporan di app/build/reports/detekt/
detekt {
    config.setFrom(rootProject.file("config/detekt.yml"))
    buildUponDefaultConfig = true
    baseline = file("detekt-baseline.xml")
}
