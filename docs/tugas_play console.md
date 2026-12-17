# TASK: Google Play Policy Compliance Audit – GABUT Launcher

Project: GABUT Launcher  
Package: `com.ganz.launcher`  
Platform: Android  
Target: Google Play Store  
Previous rejection: Invalid Data Safety Form  
Detected issues:
- Precise Location not declared
- Approximate Location not declared
- Version Code 4

## OBJECTIVE

Lakukan audit menyeluruh terhadap aplikasi untuk memastikan implementasi, permission, dependency, komunikasi jaringan, Data Safety, dan Privacy Policy sesuai dengan Google Play Developer Program Policies.

Jangan mengasumsikan aplikasi aman hanya karena developer menyatakan aplikasi berjalan offline.

## PHASE 1 – PERMISSION AUDIT

Periksa seluruh permission dari:
- AndroidManifest.xml
- Debug Manifest
- Release Manifest
- Merged Manifest
- Transitive dependencies

Periksa secara khusus:
- ACCESS_FINE_LOCATION
- ACCESS_COARSE_LOCATION
- ACCESS_BACKGROUND_LOCATION
- ACCESS_MEDIA_LOCATION
- INTERNET
- READ_MEDIA_IMAGES
- READ_MEDIA_VISUAL_USER_SELECTED
- QUERY_ALL_PACKAGES
- READ_CONTACTS
- READ_PHONE_STATE
- CAMERA
- RECORD_AUDIO

Identifikasi:
1. Permission yang digunakan aplikasi.
2. Permission yang berasal dari dependency.
3. Permission yang tidak diperlukan.
4. Alasan teknis setiap permission dipertahankan.

Jangan menghapus permission yang diperlukan tanpa memeriksa dampaknya terhadap fitur aplikasi.

## PHASE 2 – SDK & DEPENDENCY AUDIT

Audit seluruh dependency Gradle, termasuk transitive dependencies.

Periksa:
- Google Play Services
- Firebase
- Analytics SDK
- Crash Reporting SDK
- Advertising SDK
- Attribution SDK
- Location SDK
- Third-party SDK lainnya

Identifikasi apakah ada SDK yang:
- Mengumpulkan lokasi.
- Mengirim data perangkat.
- Mengumpulkan identifier.
- Mengirim crash logs.
- Mengirim analytics.
- Melakukan tracking.
- Mengirim data ke server eksternal.

Gunakan Google Play SDK Index jika relevan.

Buat tabel:
Dependency | Purpose | Data Collected | Network Transmission | Required?

## PHASE 3 – SOURCE CODE AUDIT

Telusuri seluruh source code untuk menemukan:
- LocationManager
- FusedLocationProviderClient
- Geocoder
- WebView tracking
- Analytics initialization
- Crash reporting initialization
- Advertising initialization
- HTTP clients
- Retrofit / OkHttp
- Ktor
- Firebase initialization
- Background services
- WorkManager
- Broadcast receivers

Periksa apakah aplikasi mengirim informasi pengguna atau perangkat ke endpoint eksternal.

Jangan hanya mengandalkan pencarian keyword. Telusuri alur pemanggilan dan implementasinya.

## PHASE 4 – NETWORK & DATA TRANSMISSION AUDIT

Periksa seluruh jalur komunikasi jaringan.

Identifikasi:
- Domain tujuan.
- Jenis request.
- Data yang dikirim.
- Tujuan pengiriman.
- SDK atau modul yang memulai request.
- Apakah komunikasi wajib atau opsional.

Pastikan tidak ada transmisi data lokasi yang tidak dideklarasikan.

Jika tidak ada bukti runtime yang cukup, tandai sebagai NOT VERIFIED, bukan SAFE.

## PHASE 5 – DATA SAFETY MAPPING

Buat pemetaan aktual terhadap kategori Data Safety Google Play:

- Personal Information
- Financial Information
- Health and Fitness
- Messages
- Photos and Videos
- Audio Files
- Files and Documents
- Calendar
- Contacts
- App Activity
- Web Browsing
- App Info and Performance
- Device or Other IDs
- Location

Untuk setiap kategori, tentukan:
- Collected?
- Shared?
- Processed ephemerally?
- Required or optional?
- Purpose?
- Encrypted in transit?
- Can users request deletion?

Bedakan data yang hanya diproses secara lokal dengan data yang benar-benar dikirim keluar perangkat.

Jangan menyimpulkan bahwa semua data lokal otomatis tidak relevan tanpa memeriksa kebijakan Google Play.

## PHASE 6 – GOOGLE PLAY POLICY AUDIT

Periksa relevansi kebijakan berikut:

1. User Data Policy
2. Data Safety Requirements
3. Privacy Policy Requirements
4. All Files Access
5. QUERY_ALL_PACKAGES
6. Background Location
7. Accessibility API
8. Foreground Services
9. Target API Requirements
10. App Functionality and Minimum Functionality
11. Deceptive Behavior
12. Intellectual Property
13. Store Listing Accuracy

Periksa hanya kebijakan yang relevan dengan implementasi aplikasi.

## PHASE 7 – REMEDIATION

Jika menemukan masalah:
1. Identifikasi root cause.
2. Jelaskan dampak terhadap aplikasi.
3. Buat rekomendasi perbaikan.
4. Implementasikan perbaikan yang aman dan diperlukan.
5. Jangan mengubah fitur utama launcher.
6. Jangan menghapus dependency tanpa alasan teknis.
7. Jangan mengubah deklarasi Data Safety berdasarkan asumsi.

Prioritaskan menghilangkan pengumpulan atau transmisi lokasi yang tidak diperlukan.

## PHASE 8 – FINAL VERIFICATION

Setelah perbaikan:
- Build release berhasil.
- Periksa kembali merged manifest.
- Periksa permission final.
- Periksa dependency release.
- Jalankan unit tests.
- Jalankan lint.
- Periksa network behavior jika memungkinkan.
- Pastikan tidak ada regresi fitur launcher.

## EXPECTED OUTPUT

Buat laporan:

`docs/google-play-compliance-audit.md`

Isi laporan:
1. Executive Summary
2. Permission Audit
3. Dependency & SDK Audit
4. Source Code Audit
5. Network Transmission Audit
6. Data Safety Mapping
7. Google Play Policy Checklist
8. Issues Found
9. Fixes Applied
10. Remaining Risks
11. Release Readiness

Gunakan status:
- PASS
- FAIL
- NEEDS REVIEW
- NOT VERIFIED

Jangan menyatakan aplikasi 100% compliant jika masih ada area yang belum diverifikasi.

PENTING:
Jangan membuat atau memperbarui Privacy Policy sebelum audit selesai. Jangan mengarang praktik pengumpulan data. Semua deklarasi harus sesuai implementasi aktual.