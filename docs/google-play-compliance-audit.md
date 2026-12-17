# Google Play Policy Compliance Audit – GABUT Launcher

- **Aplikasi:** GABUT Launcher
- **Package Name:** `com.ganz.launcher`
- **Versi Diaudit:** `versionCode 5` (`versionName "1.1.0"`)
- **SDK Configuration:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 37`
- **Tanggal Audit:** 2026-12-17
- **Konteks Penolakan Sebelumnya:** `versionCode 4` ditolak karena **Invalid Data Safety Form** (*Precise Location not declared*, *Approximate Location not declared*).
- **Status Kesiapan Rilis Keseluruhan:** `NEEDS REVIEW` *(Kode aplikasi sudah bersih dari lokasi & jaringan serta sudah dilengkapi Prominent Disclosure untuk Accessibility API, namun beberapa prasyarat non-kode dan verifikasi runtime masih harus diselesaikan sebelum submit ke Google Play Console).*

---

## 1. Executive Summary

| Area Audit | Status | Ringkasan Temuan |
|---|---|---|
| **Root Cause Penolakan `versionCode 4`** | `PASS` (Terselesaikan di v5) | Penyebab penolakan terkonfirmasi berasal dari fitur Weather pada commit `6308648` (`versionCode 4`) yang mendeklarasikan `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET`, dan `ACCESS_NETWORK_STATE`. Pada `versionCode 5`, fitur Weather telah dihapus total dan seluruh permission lokasi serta jaringan dihapus secara eksplisit dengan `tools:node="remove"`. |
| **Permission & Merged Manifest (Release)** | `PASS` | Merged Manifest Release final hanya memuat `QUERY_ALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, `SCHEDULE_EXACT_ALARM`, dan `com.ganz.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Nol permission lokasi, nol `INTERNET`, nol media/kontak/kamera/mikrofon. |
| **SDK & Dependency (`releaseRuntimeClasspath`)** | `PASS` | 100% Kotlin stdlib + AndroidX/Jetpack resmi. Tidak ditemukan Google Play Services, Firebase, Analytics, Crashlytics, Ads, Attribution, Location SDK, maupun HTTP client (`OkHttp`/`Retrofit`/`Ktor`). |
| **Source Code Audit** | `PASS` | Tidak ada panggilan API lokasi, WebView tracking, SDK analitik/iklan, ataupun komunikasi jaringan keluar. Seluruh pemrosesan data (daftar aplikasi terpasang, RAM/Disk, tema, jadwal kunci) bersifat lokal di perangkat. |
| **Network Transmission (Static / OS Enforcement)** | `PASS` | Tidak ada kode jaringan maupun `INTERNET` permission pada merged manifest release, sehingga Android OS memblokir akses socket/jaringan. |
| **Network Transmission (Live Runtime Capture)** | `NOT VERIFIED` | Belum dilakukan pengujian packet capture langsung (MITM/tcpdump) pada perangkat fisik/emulator di lingkungan audit ini. |
| **Accessibility API Prominent Disclosure** | `PASS` *(Diperbaiki pada Phase 7)* | Sebelumnya `MainActivity.kt` langsung membuka `Settings.ACTION_ACCESSIBILITY_SETTINGS` hanya dengan `Toast`. Kini telah ditambahkan dialog modal blocking `AccessibilityDisclosureDialog` dengan persetujuan eksplisit (**Setuju & Lanjutkan** / **Tolak**). |
| **Privacy Policy (`docs/index.md`)** | `PASS` *(Diperbarui pasca-audit)* | Dokumen `docs/index.md` telah diperbarui setelah audit selesai agar 100% sinkron dengan `versionCode 5` (`INTERNET` & `ACCESS_NETWORK_STATE` dihapus, `REQUEST_DELETE_PACKAGES` ditambahkan, serta bagian Local Processing, Accessibility prominent disclosure, dan OS backup dijelaskan secara akurat). Wajib dipublish ke URL publik sebelum submit. |
| **Play Console Declarations & Store Listing** | `NEEDS REVIEW` | Wajib memperbarui Data Safety Form, mengisi Declaration Form untuk `QUERY_ALL_PACKAGES` & `AccessibilityService` (beserta video demonstrasi), serta memverifikasi Store Listing (tidak ada klaim fitur cuaca). |

---

## 2. Permission Audit

### 2.1 Root Cause Historis (`versionCode 4` vs `versionCode 5`)

Pemeriksaan riwayat git (`git show 6308648:app/src/main/AndroidManifest.xml`) mengonfirmasi penyebab pasti penolakan Google Play pada `versionCode 4`:
- `versionCode 4` menyertakan fitur cuaca (`WeatherService.kt`, `HomeWeatherWidget.kt`) serta deklarasi manifest `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET`, dan `ACCESS_NETWORK_STATE`.
- Google Play mendeteksi deklarasi/penggunaan lokasi yang tidak dicantumkan pada Data Safety Form.
- Pada `versionCode 5`, fitur cuaca dan `LauncherAdminReceiver` (Device Admin) sudah dihapus sepenuhnya, dan manifest sumber menggunakan `tools:node="remove"` untuk mencegah permission lokasi, internet, dan media masuk kembali lewat library transitif.

### 2.2 Perbandingan Manifest (Source, Debug, Release, Merged Manifest)

Diverifikasi dari:
- Source: `app/src/main/AndroidManifest.xml`
- Debug Merged: `app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml`
- Release Merged (pasca-remediasi & `:app:assembleRelease`): `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`
- Manifest Merger Report: `app/build/outputs/logs/manifest-merger-release-report.txt`

| Permission | Source Manifest | Debug Merged | Release Merged | Sumber | Status | Alasan Teknis / Catatan |
|---|---|---|---|---|---|---|
| `ACCESS_FINE_LOCATION` | `tools:node="remove"` | Tidak ada | Tidak ada | Diblokir eksplisit | `PASS` | Dihapus; fitur cuaca sudah tidak ada. |
| `ACCESS_COARSE_LOCATION` | `tools:node="remove"` | Tidak ada | Tidak ada | Diblokir eksplisit | `PASS` | Dihapus; fitur cuaca sudah tidak ada. |
| `ACCESS_BACKGROUND_LOCATION` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak pernah digunakan. |
| `ACCESS_MEDIA_LOCATION` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak pernah digunakan. |
| `INTERNET` | `tools:node="remove"` | Tidak ada | Tidak ada | Diblokir eksplisit | `PASS` | Aplikasi murni offline; mencegah akses jaringan dari kode maupun transitif. |
| `ACCESS_NETWORK_STATE` | `tools:node="remove"` | Tidak ada | Tidak ada | Diblokir eksplisit | `PASS` | Tidak diperlukan karena aplikasi offline. |
| `READ_MEDIA_IMAGES` | `tools:node="remove"` | Tidak ada | Tidak ada | Diblokir eksplisit | `PASS` | Pemilihan wallpaper menggunakan Photo Picker / SAF sistem (`ActivityResultContracts.PickVisualMedia` / `OpenDocument`), tidak butuh akses seluruh galeri. |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak diperlukan. |
| `QUERY_ALL_PACKAGES` | Dideklarasikan | Ada | Ada | Aplikasi | `NEEDS REVIEW` | **Wajib untuk fitur inti Home Launcher** (`CATEGORY_HOME`): menampilkan seluruh aplikasi terpasang pada App Drawer, Home Grid, Favorit, dan folder Game (`PackageManagerHelper.kt`). Memerlukan Declaration Form di Play Console. |
| `READ_CONTACTS` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak digunakan. Shortcut Kontak hanya membuka aplikasi Kontak default via `Intent`. |
| `READ_PHONE_STATE` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak digunakan. |
| `CAMERA` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak digunakan. |
| `RECORD_AUDIO` | Tidak ada | Tidak ada | Tidak ada | — | `PASS` | Tidak digunakan. |
| `REQUEST_DELETE_PACKAGES` | Dideklarasikan | Ada | Ada | Aplikasi | `PASS` | Normal permission standar untuk alur "Copot Pemasangan" aplikasi dari context menu launcher (`Intent.ACTION_DELETE`). |
| `EXPAND_STATUS_BAR` | Dideklarasikan | Ada | Ada | Aplikasi | `PASS` | Digunakan untuk gestur swipe-down membuka panel notifikasi dari Home Screen (`NotificationShadeHelper.kt`). |
| `SCHEDULE_EXACT_ALARM` | Dideklarasikan | Ada | Ada | Aplikasi | `PASS` | Digunakan untuk widget **Jadwal Kunci Layar Otomatis** atas permintaan eksplisit pengguna (`LockScreenScheduler.kt`). Sudah mengecek `canScheduleExactAlarms()` pada Android 12+ dengan fallback aman `setAndAllowWhileIdle()`. |
| `com.ganz.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Auto-injected | Ada | Ada | `androidx.core:core:1.19.1` | `PASS` | Permission `protectionLevel="signature"` standar yang diinjeksi Jetpack Core untuk keamanan dynamic receiver Android 13+. Tidak mengakses data pengguna. |

### 2.3 Ringkasan Identifikasi Permission
1. **Permission yang digunakan aplikasi (4):** `QUERY_ALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, `SCHEDULE_EXACT_ALARM`.
2. **Permission dari dependency (1):** `com.ganz.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (dari `androidx.core:core:1.19.1`, signature-level, wajib untuk keamanan Jetpack).
3. **Permission yang tidak diperlukan:** Tidak ada permission yang tidak diperlukan pada merged manifest release saat ini. Seluruh permission berbahaya/berisiko (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, `READ_MEDIA_IMAGES`) sudah dihilangkan dan diblokir via `tools:node="remove"`.
4. **Komponen sistem dari dependency di Merged Manifest Release:**
   - `androidx.startup.InitializationProvider` (`exported="false"`) — inisialisasi `EmojiCompat`, `ProcessLifecycle`, `ProfileInstaller`.
   - `androidx.room.MultiInstanceInvalidationService` (`exported="false"`) — sinkronisasi lokal database Room.
   - `androidx.profileinstaller.ProfileInstallReceiver` (`exported="true"`, `permission="android.permission.DUMP"`) — optimasi Baseline Profile oleh Android runtime/shell, tidak mengumpulkan data pengguna.

---

## 3. Dependency & SDK Audit

Audit dilakukan terhadap `app/build.gradle.kts`, `gradle/libs.versions.toml`, dan seluruh pohon dependensi transitif melalui perintah:
`.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath --console=plain`

### 3.1 Pemeriksaan Kategori SDK Berisiko

| Kategori SDK | Ditemukan di `releaseRuntimeClasspath`? | Status |
|---|---|---|
| Google Play Services (`com.google.android.gms:*`) | Tidak (0 match) | `PASS` |
| Firebase (`com.google.firebase:*`) | Tidak (0 match) | `PASS` |
| Analytics SDK (GA, Mixpanel, Amplitude, dll.) | Tidak (0 match) | `PASS` |
| Crash Reporting SDK (Crashlytics, Sentry, Bugsnag, dll.) | Tidak (0 match) | `PASS` |
| Advertising SDK (AdMob, Meta Audience Network, dll.) | Tidak (0 match) | `PASS` |
| Attribution / Tracking SDK (AppsFlyer, Adjust, Branch, Facebook) | Tidak (0 match) | `PASS` |
| Location SDK (`play-services-location`, dll.) | Tidak (0 match) | `PASS` |
| HTTP Client SDK (`OkHttp`, `Retrofit`, `Ktor`, `Volley`) | Tidak (0 match) | `PASS` |

*(Google Play SDK Index tidak menunjukkan paparan SDK pihak ketiga karena seluruh dependensi rilis hanya berasal dari AndroidX/Jetpack resmi dan Kotlin/JetBrains stdlib).*

### 3.2 Tabel Audit Dependency (`releaseRuntimeClasspath`)

| Dependency | Purpose | Data Collected | Network Transmission | Required? |
|---|---|---|---|---|
| `androidx.core:core-ktx:1.19.1` (+ `core:1.19.1`) | Utilitas kompatibilitas AndroidX & API OS | Tidak ada | Tidak | Ya |
| `androidx.compose:compose-bom:2025.02.00` (`ui`, `ui-graphics`, `ui-tooling-preview`, `material3`, `material-icons-extended`) | Rendering UI deklaratif Jetpack Compose & ikon Material 3 | Tidak ada | Tidak | Ya |
| `androidx.activity:activity-compose:1.10.1` | Integrasi `ComponentActivity`, edge-to-edge, Photo Picker / ActivityResult | Tidak ada | Tidak | Ya |
| `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7` & `lifecycle-runtime-compose:2.8.7` | Manajemen lifecycle & state Compose | Tidak ada | Tidak | Ya |
| `androidx.palette:palette-ktx:1.0.0` | Ekstraksi palet warna wallpaper secara lokal di perangkat (Auto-Theme) | Tidak ada (proses bitmap lokal) | Tidak | Ya |
| `androidx.room:room-runtime:2.8.5` & `room-ktx:2.8.5` (+ `sqlite-*`) | Database SQLite lokal untuk item Home, Favorit, Recents, Tema | Lokal di perangkat saja | Tidak | Ya |
| `androidx.datastore:datastore-preferences:1.1.2` (+ transitif `okio-jvm:3.4.0`, `datastore-core-okio`) | Penyimpanan key-value lokal (legacy `LauncherPreferencesRepository.kt`) | Lokal di perangkat saja (saat ini tidak dipakai runtime) | Tidak (`okio` hanya dipakai untuk file I/O lokal oleh DataStore) | Tidak *(legacy tidak terpakai; dipertahankan sementara sesuai guardrail audit)* |
| `org.jetbrains.kotlin:kotlin-stdlib:2.1.10` & `kotlinx-coroutines-android` & `kotlinx-serialization-core` | Runtime bahasa Kotlin, konkurensi lokal, serialisasi internal Compose/Room | Tidak ada | Tidak | Ya |
| `androidx.profileinstaller:profileinstaller` *(transitif)* | Optimasi startup aplikasi via Baseline Profile lokal | Tidak ada | Tidak | Ya (transitif AndroidX) |
| `androidx.startup:startup-runtime` *(transitif)* | Inisialisasi komponen AndroidX (`EmojiCompat`, `Lifecycle`, `ProfileInstaller`) | Tidak ada | Tidak | Ya (transitif AndroidX) |
| `androidx.emoji2:emoji2` *(transitif)* | Dukungan rendering emoji pada Compose/AndroidX | Tidak ada | Tidak | Ya (transitif AndroidX) |
| `com.google.guava:listenablefuture:1.0` *(transitif)* | Stub kompatibilitas interface `ListenableFuture` | Tidak ada | Tidak | Ya (transitif AndroidX) |
| `androidx.compose.ui:ui-tooling` *(debugImplementation only)* | Preview Compose pada build Debug saja (tidak masuk APK/AAB Release) | Tidak ada | Tidak | Ya (Debug only) |

---

## 4. Source Code Audit

Penelusuran menyeluruh dilakukan pada seluruh direktori `app/src/main/java/com/ganz/launcher/**` dan `app/src/main/res/**` termasuk analisis alur pemanggilan:

| Target Audit (Phase 3) | Hasil Penelusuran & Alur Implementasi | Status |
|---|---|---|
| `LocationManager` | Tidak ditemukan di seluruh source code. | `PASS` |
| `FusedLocationProviderClient` | Tidak ditemukan di seluruh source code. | `PASS` |
| `Geocoder` | Tidak ditemukan di seluruh source code. | `PASS` |
| WebView / WebView tracking | Tidak ada `WebView`, `loadUrl`, atau `JavascriptInterface` di seluruh source code. | `PASS` |
| Analytics initialization | Tidak ditemukan. | `PASS` |
| Crash reporting initialization | Tidak ditemukan. | `PASS` |
| Advertising initialization | Tidak ditemukan. | `PASS` |
| HTTP clients (`HttpURLConnection`, `URL.openConnection`, `Socket`) | Tidak ditemukan di seluruh source code. | `PASS` |
| Retrofit / OkHttp | Tidak ditemukan di source code maupun dependency. | `PASS` |
| Ktor | Tidak ditemukan di source code maupun dependency. | `PASS` |
| Firebase initialization | Tidak ditemukan; tidak ada `google-services.json`. | `PASS` |
| Background services | 1) `LockScreenAccessibilityService.kt`: hanya memegang `WeakReference` service dan mengeksekusi `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)` pada Android 9+; `canRetrieveWindowContent="false"`, `onAccessibilityEvent()` kosong, nol logging/reading konten layar.<br>2) `androidx.room.MultiInstanceInvalidationService` (`exported="false"`): internal Room lokal. | `PASS` |
| WorkManager | Tidak digunakan. | `PASS` |
| Broadcast receivers | 1) `LockScreenAlarmReceiver.kt` (`exported="false"`): hanya menerima action internal `ACTION_EXECUTE_SCHEDULED_LOCK` dari `AlarmManager` untuk menjalankan `triggerScheduledLockIfDue()`.<br>2) Dynamic receivers di `MainActivity.kt`: `ACTION_PACKAGE_ADDED/REMOVED/CHANGED` (memperbarui daftar aplikasi & folder Game lokal) dan `ACTION_WALLPAPER_CHANGED` (memperbarui warna Auto-Theme lokal). Keduanya diregister dengan `RECEIVER_EXPORTED` pada API 33+ karena menerima system broadcast.<br>3) `ProfileInstallReceiver` (transitif AndroidX, `permission="DUMP"`). | `PASS` |

### Catatan Implementasi Pemrosesan Data Lokal & Higienitas Kode
- **`PackageManagerHelper.kt`**: Membaca daftar aplikasi terpasang (`ACTION_MAIN` + `CATEGORY_LAUNCHER`), ikon aplikasi, dan meluncurkan aplikasi/shortcut sistem (Kontak, Galeri, Musik, Pengaturan, Uninstall) via `Intent`. Tidak ada data yang meninggalkan perangkat.
- **`PerformanceMonitor.kt`**: Membaca `ActivityManager.MemoryInfo` dan `StatFs` lokal untuk menampilkan pemakaian RAM & penyimpanan pada Performance Widget serta menjalankan `System.gc()` + `trimMemory` lokal. Tidak ada telemetri keluar.
- **`LauncherRepositoryImpl.kt` & `LauncherDatabase.kt`**: Menyimpan konfigurasi Home grid, Favorit, Recents, folder, dan tema warna secara lokal di SQLite (Room) dan `SharedPreferences` (`MODE_PRIVATE`).
- **`NotificationShadeHelper.kt`**: Menggunakan refleksi pada hidden API `android.app.StatusBarManager#expandNotificationsPanel` dengan fallback `sendBroadcast(Intent("android.intent.action.EXPAND_STATUS_BAR"))`. Tidak mengirim data pengguna, namun berpotensi gagal diam-diam pada versi Android tertentu karena pembatasan hidden API.
- **`LauncherPreferencesRepository.kt`**: Kode legacy berbasis DataStore yang saat ini tidak dipanggil di mana pun pada runtime.

---

## 5. Network Transmission Audit

### 5.1 Analisis Statis & Pembatasan Level OS (`PASS`)
- **Domain tujuan:** Tidak ada (0 URL/endpoint HTTP/HTTPS di seluruh source code dan konfigurasi aplikasi).
- **Jenis request:** Tidak ada.
- **Data yang dikirim:** Tidak ada.
- **Tujuan pengiriman:** Tidak ada.
- **SDK atau modul yang memulai request:** Tidak ada.
- **Wajib atau opsional:** Tidak berlaku (aplikasi sepenuhnya offline).
- **Penegakan OS Android:** `android.permission.INTERNET` dan `android.permission.ACCESS_NETWORK_STATE` secara eksplisit dihapus via `tools:node="remove"` di `AndroidManifest.xml` dan terkonfirmasi **tidak ada** pada Release Merged Manifest. Tanpa `INTERNET` permission, kernel Android menolak pembuatan network socket oleh proses aplikasi.
- **Transmisi Lokasi:** Tidak ada kode lokasi, tidak ada permission lokasi, dan tidak ada kemampuan jaringan — sehingga tidak ada transmisi data lokasi yang tidak dideklarasikan.

### 5.2 Verifikasi Runtime Dinamik (`NOT VERIFIED`)
- **Status:** `NOT VERIFIED` *(bukan `SAFE`)*.
- **Alasan:** Di lingkungan audit ini tidak dijalankan capture trafik jaringan langsung pada perangkat fisik/emulator (misalnya via `adb tcpdump`, Android Studio Network Inspector, atau proxy MITM) selama skenario penggunaan penuh aplikasi.
- **Rekomendasi Opsional:** Sebelum upload final ke Play Console, jalankan APK/AAB release di perangkat uji sembari memantau Android Studio Network Inspector atau `adb shell dumpsys netstats` untuk mengonfirmasi secara empiris `0 bytes` trafik jaringan dari UID `com.ganz.launcher`.

---

## 6. Data Safety Mapping

Sesuai definisi resmi Google Play Data Safety: **"Collection"** berarti mengirimkan data keluar perangkat (*off-device*). Pemrosesan yang murni terjadi di dalam perangkat dan tidak pernah dikirim keluar perangkat **tidak dianggap sebagai "Collection"**, kecuali jika disinkronkan ke server developer atau pihak ketiga.

> **Catatan Penting Mengenai Android Auto Backup (`android:allowBackup="true"`):**
> `AndroidManifest.xml` saat ini mengaktifkan `android:allowBackup="true"` dengan `backup_rules.xml` dan `data_extraction_rules.xml` berisi template komentar default. Apabila pengguna mengaktifkan Google Auto Backup pada level sistem Android, OS Android dapat mencadangkan database Room lokal & SharedPreferences ke Google Drive pribadi pengguna (bukan dikumpulkan developer). Meski pencadangan OS standar biasanya tidak dihitung sebagai pengumpulan data oleh developer, disarankan meninjau aturan `data_extraction_rules.xml` / `backup_rules.xml` agar eksplisit (atau menonaktifkan cloud backup jika ingin jaminan strictly on-device).

| Kategori Data Safety Google Play | Collected? | Shared? | Processed Ephemerally? | Required or Optional? | Purpose? | Encrypted in Transit? | Can Users Request Deletion? | Catatan Aktual (Lokal vs Transmisi) |
|---|---|---|---|---|---|---|---|---|
| **1. Personal Information** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak ada akun, login, nama, email, alamat, atau telepon yang dikumpulkan. |
| **2. Financial Information** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak ada pembayaran, billing, atau data finansial. |
| **3. Health and Fitness** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak diakses maupun dikumpulkan. |
| **4. Messages** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak diakses maupun dikumpulkan. |
| **5. Photos and Videos** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Wallpaper pilihan user dibaca lokal via SAF/Photo Picker hanya untuk tampilan latar & ekstraksi warna palet lokal; shortcut Galeri hanya mengirim `Intent` ke app Galeri sistem. Tidak pernah dikirim keluar perangkat. |
| **6. Audio Files** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak mengakses/membaca file audio. Shortcut Musik hanya meluncurkan aplikasi Musik via `Intent`. |
| **7. Files and Documents** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak mengakses file/dokumen pengguna. |
| **8. Calendar** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak diakses maupun dikumpulkan. |
| **9. Contacts** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak ada `READ_CONTACTS`; shortcut Kontak hanya membuka app Kontak sistem via `Intent`. |
| **10. App Activity** *(termasuk Installed Apps)* | Tidak | Tidak | N/A *(diproses lokal di perangkat)* | N/A | N/A | N/A | N/A *(hapus data aplikasi / uninstall menghapus DB lokal)* | Daftar aplikasi terpasang (`QUERY_ALL_PACKAGES`), Favorit, dan Recents diproses & disimpan **100% lokal** di Room DB agar launcher berfungsi. Tidak pernah dikirim ke server mana pun (nol `INTERNET` permission). |
| **11. Web Browsing** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak ada WebView maupun riwayat penjelajahan. |
| **12. App Info and Performance** | Tidak | Tidak | N/A *(diproses lokal di perangkat)* | N/A | N/A | N/A | N/A | `PerformanceMonitor.kt` membaca RAM & Disk (`ActivityManager.MemoryInfo`, `StatFs`) hanya untuk tampilan widget lokal. Tidak ada crash/diagnostic SDK yang mengirim data keluar. |
| **13. Device or Other IDs** | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | Tidak membaca Advertising ID, Android ID, IMEI, atau identifier pelacakan apa pun. |
| **14. Location** *(Precise & Approximate)* | Tidak | Tidak | N/A | N/A | N/A | N/A | N/A | **Terselesaikan dari penolakan v4:** Seluruh kode cuaca & permission lokasi sudah dihapus dan diblokir via `tools:node="remove"`. Tidak ada akses maupun transmisi lokasi. |

**Implikasi untuk Data Safety Form di Google Play Console (`versionCode 5`):**
- Jawaban utama: **"No, this app does not collect or share any user data"** *(konsisten dengan implementasi aktual `versionCode 5`, dengan catatan tidak ada transmisi keluar perangkat dan Privacy Policy `docs/index.md` harus diperbarui terlebih dahulu agar konsisten).*

---

## 7. Google Play Policy Checklist

| # | Kebijakan Google Play | Relevansi | Status | Evaluasi & Tindakan yang Diperlukan |
|---|---|---|---|---|
| 1 | **User Data Policy** | Tinggi | `PASS` | Tidak ada pengumpulan, penjualan, atau pembagian data pengguna secara diam-diam. Akses lokal minimal sesuai fungsi launcher. |
| 2 | **Data Safety Requirements** | Tinggi | `NEEDS REVIEW` | Kode `versionCode 5` sudah bersih dari lokasi & jaringan. Developer wajib mengisi ulang/memperbarui Data Safety Form di Play Console agar sesuai `versionCode 5` (tanpa lokasi) sebelum submit. |
| 3 | **Privacy Policy Requirements** | Tinggi | `PASS` *(Pasca-update)* | `docs/index.md` telah diperbarui agar 100% akurat terhadap `versionCode 5` (menghapus `INTERNET` & `ACCESS_NETWORK_STATE`, menambahkan `REQUEST_DELETE_PACKAGES`, menjelaskan pemrosesan lokal & prominent disclosure Accessibility). Pastikan versi terbaru ini sudah ter-deploy ke URL Privacy Policy publik di Play Console. |
| 4 | **All Files Access** | Tidak Relevan | `PASS` | Tidak mendeklarasikan `MANAGE_EXTERNAL_STORAGE` maupun akses penyimpanan luas. |
| 5 | **QUERY_ALL_PACKAGES** | Tinggi | `NEEDS REVIEW` | **Valid secara teknis** karena aplikasi adalah Android Home/Launcher (`CATEGORY_HOME`). Wajib mengisi **Permissions Declaration Form** di Play Console menjelaskan bahwa `QUERY_ALL_PACKAGES` digunakan semata-mata untuk fungsionalitas inti launcher. |
| 6 | **Background Location** | Rendah (Historis) | `PASS` | Tidak ada `ACCESS_BACKGROUND_LOCATION`, `ACCESS_FINE_LOCATION`, maupun `ACCESS_COARSE_LOCATION` pada merged manifest. |
| 7 | **Accessibility API** | Tinggi | `NEEDS REVIEW` | **Kode: `PASS`** — `LockScreenAccessibilityService` menggunakan `canRetrieveWindowContent="false"`, `onAccessibilityEvent()` kosong, semata-mata menjalankan `GLOBAL_ACTION_LOCK_SCREEN`, dan kini dilindungi modal **Prominent Disclosure & Affirmative Consent** (`AccessibilityDisclosureDialog.kt`). **Play Console: `NEEDS REVIEW`** — wajib mengisi Accessibility API Declaration Form dan melampirkan tautan video YouTube yang menampilkan alur Prominent Disclosure hingga kunci layar. |
| 8 | **Foreground Services** | Tidak Relevan | `PASS` | Tidak ada `FOREGROUND_SERVICE` maupun `startForeground()`. |
| 9 | **Target API Requirements** | Tinggi | `PASS` | `targetSdk = 36` (`compileSdk = 37`), memenuhi persyaratan target API terbaru Google Play. |
| 10 | **App Functionality and Minimum Functionality** | Sedang | `PASS` | Aplikasi menyediakan fungsionalitas launcher lengkap (Home workspace multi-halaman, App Drawer, Search, Favorites, Recents, Widget sistem & internal, Auto-Lock, Performance monitor, Kustomisasi tema & wallpaper). |
| 11 | **Deceptive Behavior** | Sedang | `PASS` | Tidak ada perilaku tersembunyi, iklan terselubung, atau permintaan izin manipulatif. Dialog disclosure menjelaskan sifat opsional layanan Aksesibilitas secara transparan. |
| 12 | **Intellectual Property** | Sedang | `NEEDS REVIEW` | Tidak ditemukan aset bermerek pihak ketiga di source code. Fitur `PinnedFavorites` menyematkan paket berawalan `com.ganz.` milik developer sendiri. Pastikan ikon, nama aplikasi, dan tangkapan layar Play Store bebas dari merek dagang pihak ketiga. |
| 13 | **Store Listing Accuracy** | Tinggi | `NEEDS REVIEW` | Halaman Play Store belum terpublikasi (HTTP 404). Pastikan deskripsi, screenshot, dan "What's New" di Play Console **tidak lagi menyebutkan fitur cuaca/weather** serta menjelaskan fitur Auto-Lock berbasis Aksesibilitas secara akurat. |

---

## 8. Issues Found

| ID | Tingkat Keparahan | Area | Root Cause | Dampak | Status Saat Ini |
|---|---|---|---|---|---|
| **ISS-01** | `CRITICAL` *(Historis v4)* | Location / Data Safety | Commit `6308648` (`versionCode 4`) memiliki fitur cuaca dengan `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET`, `ACCESS_NETWORK_STATE` yang tidak dideklarasikan di Data Safety Form. | Penolakan langsung pada review `versionCode 4`. | **FIXED** *(Sudah dihapus di `versionCode 5` + diverifikasi tidak ada di merged manifest).* |
| **ISS-02** | `CRITICAL` | Accessibility API Policy | `MainActivity.kt` (`requestLockPermission()`) sebelumnya hanya menampilkan `Toast` dan langsung membuka `Settings.ACTION_ACCESSIBILITY_SETTINGS` tanpa modal in-app Prominent Disclosure & Affirmative Consent. | Risiko tinggi penolakan Play Store karena melanggar syarat Prominent Disclosure untuk non-accessibility-tool yang memakai `AccessibilityService`. | **FIXED** *(Remediasi diterapkan pada Phase 7).* |
| **ISS-03** | `HIGH` | Privacy Policy (`docs/index.md`) | Bagian 3 (`Permissions`) di `docs/index.md` sebelumnya masih mencantumkan `INTERNET` dan `ACCESS_NETWORK_STATE`, serta belum mencantumkan `REQUEST_DELETE_PACKAGES`. | Ketidaksesuaian antara Privacy Policy dengan manifest & perilaku aktual APK dapat memicu penolakan review Data Safety / Privacy Policy. | **FIXED** *(Diperbarui pasca-audit pada `docs/index.md`; tinggal push/publish ke URL publik).* |
| **ISS-04** | `MEDIUM` | Play Console Declarations | Aplikasi menggunakan `QUERY_ALL_PACKAGES` dan `AccessibilityService` (`BIND_ACCESSIBILITY_SERVICE`) yang wajib dideklarasikan melalui formulir deklarasi khusus di Play Console (termasuk video demonstrasi Accessibility). | Penolakan otomatis jika formulir deklarasi di Play Console kosong atau tidak sinkron dengan perilaku APK. | **OPEN (`NEEDS REVIEW`)** *(Tindakan manual di Google Play Console).* |
| **ISS-05** | `LOW` | Auto Backup Config | `android:allowBackup="true"` dengan `backup_rules.xml` & `data_extraction_rules.xml` masih berupa template komentar bawaan. | OS Android dapat mencadangkan Room DB/SharedPreferences ke Google Drive pribadi pengguna jika Auto Backup aktif di perangkat. | **OPEN (`NEEDS REVIEW`)** *(Opsional: tambahkan aturan eksplisit atau set `allowBackup="false"` bila diinginkan).* |
| **ISS-06** | `LOW` | Code Hygiene / Unused Dependency | `LauncherPreferencesRepository.kt` dan dependency `androidx.datastore:datastore-preferences:1.1.2` tidak lagi dipanggil di runtime (app menggunakan Room DB). | Menambah sedikit ukuran APK (tetap aman secara privasi/kebijakan; `okio` hanya file I/O lokal). Tidak dihapus pada audit ini karena tidak berdampak pada kebijakan. | **INFO** *(Technical debt opsional).* |
| **ISS-07** | `LOW` | Hidden API Reflection | `NotificationShadeHelper.kt` menggunakan refleksi pada `android.app.StatusBarManager#expandNotificationsPanel` dengan fallback broadcast. | Tidak melanggar kebijakan privasi/data, namun gestur swipe-down panel notifikasi dapat gagal diam-diam pada beberapa OEM / versi Android baru. | **INFO** *(Observasi teknis).* |

---

## 9. Fixes Applied

### 9.1 Perbaikan Kode (Phase 7 — Remediating ISS-02)
1. **Membuat [`AccessibilityDisclosureDialog.kt`](file:///D:/Agung/GABUT/app/src/main/java/com/ganz/launcher/feature/home/widgets/lockscreen/AccessibilityDisclosureDialog.kt):**
   - Menambahkan dialog modal blocking (`dismissOnClickOutside = false`, dapat digulir vertikal untuk layar kecil) yang menampilkan **Pengungkapan Layanan Aksesibilitas** secara jelas sebelum pengguna diarahkan ke Pengaturan Aksesibilitas Android.
   - Menjelaskan secara eksplisit: penggunaan `Android AccessibilityService API` (*"GABUT Auto Kunci Layar"*), tujuan tunggal mengunci layar via `GLOBAL_ACTION_LOCK_SCREEN` agar biometrik tetap berfungsi, jaminan tidak membaca konten layar / tidak merekam input / tidak mengumpulkan atau membagikan data, sifat opsional izin, serta tombol persetujuan eksplisit **"Setuju & Lanjutkan"** dan **"Tolak"**.
2. **Memperbarui [`MainActivity.kt`](file:///D:/Agung/GABUT/app/src/main/java/com/ganz/launcher/MainActivity.kt):**
   - Mengubah `requestLockPermission()` agar memicu `showAccessibilityDisclosureState.value = true` sebagai gatekeeper (menggantikan redirect langsung ke `Settings.ACTION_ACCESSIBILITY_SETTINGS`).
   - Menambahkan `proceedToAccessibilitySettings()` (hanya dijalankan jika pengguna menekan **"Setuju & Lanjutkan"**) dan `declineAccessibilityDisclosure()` (menutup dialog serta membersihkan `pendingLockSchedule` & `pendingImmediateLock` tanpa membuka Pengaturan jika pengguna menekan **"Tolak"** atau tombol Back).
   - Seluruh jalur masuk fitur kunci layar (`onRequestDeviceAdmin`, `onScheduleLock`, `onLockNow`) melewati gatekeeper yang sama tanpa mengubah fungsionalitas inti launcher.

### 9.2 Hasil Verifikasi Akhir (Phase 8)
| Pemeriksaan | Perintah / Artefak | Hasil | Status |
|---|---|---|---|
| **Release Build (R8 + Resource Shrinking)** | `.\gradlew.bat :app:assembleRelease` -> `app/build/outputs/apk/release/app-release-unsigned.apk` (`versionCode 5`, `versionName 1.1.0`) | `BUILD SUCCESSFUL` (termasuk `:app:minifyReleaseWithR8`, `:app:optimizeReleaseResources`, `:app:lintVitalRelease`) | `PASS` |
| **Re-verifikasi Release Merged Manifest** | `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml` | Terkonfirmasi hanya 4 permission app (`QUERY_ALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, `SCHEDULE_EXACT_ALARM`) + 1 permission signature AndroidX. Nol lokasi, nol `INTERNET`. | `PASS` |
| **Dependency Release** | `.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath` | Tidak ada perubahan dependency; nol third-party tracking/location/network SDK. | `PASS` |
| **Unit Tests** | `.\gradlew.bat :app:testDebugUnitTest` | **22/22 test PASSED** (0 failures, 0 skipped): `HomeWorkspaceTest` (11), `PinnedFavoritesTest` (3), `LockScheduleCalculatorTest` (3), `PerformanceMonitorTest` (3), `PackageManagerHelperTest` (1), `ExampleUnitTest` (1). | `PASS` |
| **Android Lint** | `.\gradlew.bat :app:lintDebug` & `:app:lintVitalRelease` | **0 Errors**; tidak ada warning keamanan/privasi/permission. Hanya warning pemeliharaan standar (`OldTargetApi` 36 vs 37, `GradleDependency`, `UnusedResources`, `UseKtx`, `MonochromeLauncherIcon`, `DiscouragedApi` portrait lock). | `PASS` |
| **Regresi Fitur Launcher** | Analisis kode + unit tests + build release | Tidak ada perubahan perilaku pada Home grid, App Drawer, Favorites, Game folder, Performance widget, maupun Settings. | `PASS` |
| **Runtime Network Capture** | Tidak dieksekusi pada perangkat fisik/emulator | Belum diverifikasi secara dinamik pada runtime. | `NOT VERIFIED` |

---

## 10. Remaining Risks

1. **Publikasi Privacy Policy (`NEEDS REVIEW`):**
   - `docs/index.md` sudah diperbarui secara lokal agar 100% sinkron dengan `versionCode 5`. Pastikan perubahan ini sudah di-commit/push ke GitHub Pages (atau URL Privacy Policy publik yang terdaftar di Play Console) sebelum mengajukan review.
2. **Deklarasi Google Play Console Belum Terverifikasi (`NEEDS REVIEW` — Blocker Sebelum Submit):**
   - **Data Safety Form:** Pastikan seluruh kategori (terutama *Precise Location* & *Approximate Location*) disetel tidak dikumpulkan/tidak dibagikan sesuai `versionCode 5`.
   - **`QUERY_ALL_PACKAGES` Declaration:** Jelaskan penggunaan inti sebagai Android Home/Launcher (`CATEGORY_HOME`).
   - **Accessibility API Declaration + Video Demo:** Rekam dan unggah video singkat (YouTube unlisted/public) yang memperlihatkan pengguna menekan fitur Kunci Layar -> munculnya dialog **Pengungkapan Layanan Aksesibilitas** -> pengguna menekan **Setuju & Lanjutkan** -> mengaktifkan *GABUT Auto Kunci Layar* -> fungsi kunci layar berjalan.
   - **Store Listing:** Pastikan teks & tangkapan layar tidak lagi menyebutkan fitur cuaca/weather.
3. **Verifikasi Jaringan Runtime (`NOT VERIFIED`):**
   - Meski secara statis & kernel OS sudah diblokir tanpa `INTERNET` permission, capture jaringan runtime pada perangkat nyata belum dilakukan.
4. **Konfigurasi Android Auto Backup (`NEEDS REVIEW` — Risiko Rendah):**
   - Pertimbangkan meninjau `backup_rules.xml` & `data_extraction_rules.xml` (atau menonaktifkan cloud backup) agar konsisten dengan klaim penyimpanan 100% lokal di perangkat.

---

## 11. Release Readiness

- **Status Kesiapan Rilis:** **`NEEDS REVIEW`** *(Siap secara kode untuk `versionCode 5`, belum 100% siap upload sebelum tindakan prasyarat Play Console & Privacy Policy diselesaikan).*

### Checklist Wajib Sebelum Upload `versionCode 5` ke Google Play Console
- [x] **Perbarui Privacy Policy** ([`docs/index.md`](file:///D:/Agung/GABUT/docs/index.md)): `INTERNET` & `ACCESS_NETWORK_STATE` dihapus, `REQUEST_DELETE_PACKAGES` ditambahkan, tanggal *Last Updated* diperbarui (17 Desember 2026). *(Pastikan sudah di-push/publish ke URL publik).*
- [ ] **Perbarui Data Safety Form** di Play Console: nyatakan aplikasi tidak mengumpulkan dan tidak membagikan data pengguna (termasuk memastikan tidak ada sisa deklarasi/konflik *Location* dari `versionCode 4`).
- [ ] **Lengkapi `QUERY_ALL_PACKAGES` Declaration Form** di Play Console untuk kategori Home/Launcher.
- [ ] **Lengkapi Accessibility API Declaration Form** di Play Console + lampirkan video demonstrasi Prominent Disclosure (`AccessibilityDisclosureDialog`) dan aksi `GLOBAL_ACTION_LOCK_SCREEN`.
- [ ] **Verifikasi Store Listing** (deskripsi & screenshot sesuai `versionCode 5`, tanpa referensi fitur Weather).
- [ ] *(Direkomendasikan)* Lakukan smoke test instalasi APK/AAB release bertanda tangan (*signed*) pada perangkat Android 9+ untuk menguji alur dialog Prominent Disclosure, jadwal kunci layar, dan memverifikasi 0 trafik jaringan secara runtime.
