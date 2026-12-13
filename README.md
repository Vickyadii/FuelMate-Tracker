# ⛽ FuelMate Tracker

**FuelMate Tracker** adalah aplikasi mobile berbasis Android (Java & SQLite) yang dirancang untuk membantu pengendara mencatat pengeluaran bahan bakar minyak (BBM), menganalisis tingkat efisiensi konsumsi kendaraan (`km/Liter` dan `Rp/km`), memantau jadwal perawatan rutin, serta menyusun laporan riwayat pengisian dalam format PDF secara mandiri dan *offline*.

---

## 📋 Informasi Pengembang & Akademik

* **Nama Lengkap:** Vicky Priyadi
* **NIM:** 231011450110
* **Kelas:** 06TPLE004
* **Program Studi:** Teknik Informatika – Fakultas Ilmu Komputer, Universitas Pamulang
* **Mata Kuliah:** Mobile Pemrograman
* **Package Name:** `id.vicky.fuelmatetracker`

---

## 🎯 Latar Belakang & Tujuan Aplikasi

Sebagian besar pengendara kendaraan bermotor sering kali tidak mengetahui secara pasti berapa rata-rata konsumsi bahan bakar kendaraan mereka, jenis BBM mana yang sebenarnya paling ekonomis per kilometernya, serta kapan waktu ideal untuk mengganti oli mesin berdasarkan jarak tempuh aktual.

**FuelMate Tracker** hadir sebagai solusi pencatatan terpadu yang mengubah data pengisian bensin harian menjadi informasi analitis yang mudah dipahami, sekaligus menyediakan utilitas praktis seperti kalkulator perjalanan dan ekspor laporan PDF.

---

## ✨ Fitur Utama (12 Activity Terintegrasi)

Aplikasi ini dibangun dengan arsitektur **12 Activity** yang saling terhubung dengan penyimpanan lokal **SQLite** dan **SharedPreferences**:

1. **`SplashActivity` (Layar Pembuka)**
   Menampilkan identitas visual aplikasi saat pertama kali dijalankan sebelum mengarahkan pengguna ke halaman utama.
2. **`MainActivity` (Dashboard Utama & Riwayat)**
   Menampilkan ringkasan performa kendaraan secara *real-time* (rata-rata `km/L`, biaya per kilometer `Rp/km`, total pengeluaran bulan ini, total jarak tempuh, dan total liter), dilengkapi filter jenis BBM dan daftar riwayat (`RecyclerView`) dengan *badge* indikator efisiensi (*Irit*, *Normal*, *Boros*).
3. **`AddEditFuelActivity` (Formulir Catat & Edit Pengisian BBM)**
   Halaman input transaksi pengisian BBM dengan kalkulasi otomatis estimasi volume liter dan selisih jarak odometer secara langsung saat mengetik (*live preview*).
4. **`VisualChartActivity` (Grafik Tren Efisiensi)**
   Visualisasi grafik batang (*Custom Canvas Bar Chart*) yang membandingkan tingkat keiritan `km/L` dari waktu ke waktu terhadap garis standar target irit kendaraan.
5. **`FuelBudgetActivity` (Anggaran BBM Bulanan)**
   Fitur kontrol batas pengeluaran bensin per bulan lengkap dengan indikator persentase (*Progress Bar*) dan estimasi sisa jatah liter yang masih tersedia.
6. **`FuelComparisonActivity` (Komparasi BBM Subsidi vs Non-Subsidi)**
   Simulasi perbandingan biaya per kilometer dan proyeksi penghematan bulanan/tahunan antara dua jenis BBM (misalnya Pertalite vs Pertamax).
7. **`StatisticsActivity` (Statistik & Analisis per Jenis BBM)**
   Menyajikan rincian agregat pengeluaran, frekuensi pengisian, volume liter, serta rata-rata efisiensi yang dikelompokkan berdasarkan masing-masing jenis BBM.
8. **`TripCalculatorActivity` (Kalkulator Estimasi Biaya Perjalanan)**
   Menghitung kebutuhan liter bensin, total biaya perjalanan jarak jauh, serta pembagian biaya patungan (*split bill*) per penumpang.
9. **`ServiceReminderActivity` (Pengingat Servis & Ganti Oli)**
   Memantau sisa jarak tempuh menuju jadwal servis/ganti oli berikutnya secara otomatis berdasarkan angka odometer terakhir yang tercatat.
10. **`TaxDocumentReminderActivity` (Pengingat Pajak STNK & Masa Berlaku SIM)**
    Menyimpan tanggal jatuh tempo pajak tahunan STNK dan masa berlaku SIM dengan penghitung mundur hari (`H-`).
11. **`RefuelReceiptGalleryActivity` (Detail Struk Digital & Lampiran Foto SPBU)**
    Menampilkan rincian transaksi dalam format struk digital serta mendukung lampiran foto bukti struk SPBU dari galeri perangkat.
12. **`VehicleProfileExportActivity` (Profil Kendaraan & Ekspor Laporan PDF)**
    Mengatur identitas kendaraan (nama kendaraan, pelat nomor, target `km/L`) serta men-generate laporan riwayat pengisian BBM dan lokasi SPBU langsung ke file **PDF** siap cetak/bagikan.

---

## 🛠️ Teknologi & Arsitektur yang Digunakan

* **Bahasa Pemrograman:** Java (JDK 17)
* **IDE:** Android Studio
* **Database Lokal:** SQLite (`SQLiteOpenHelper`) dengan fitur rekalkulasi otomatis selisih jarak dan efisiensi antar pengisian
* **Penyimpanan Konfigurasi:** `SharedPreferences`
* **Pembuatan Dokumen:** Android Native `android.graphics.pdf.PdfDocument` (tanpa dependensi eksternal)
* **Grafik Visual:** Custom `View` & `android.graphics.Canvas`
* **Komponen UI:** Material Components (`ExtendedFloatingActionButton`, `CardView`, `RecyclerView`, `CoordinatorLayout`)

---

## 📁 Struktur Proyek

```text
FuelMateTracker/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/id/vicky/fuelmatetracker/
│   │   ├── SplashActivity.java
│   │   ├── MainActivity.java
│   │   ├── AddEditFuelActivity.java
│   │   ├── VisualChartActivity.java
│   │   ├── FuelBudgetActivity.java
│   │   ├── FuelComparisonActivity.java
│   │   ├── StatisticsActivity.java
│   │   ├── TripCalculatorActivity.java
│   │   ├── ServiceReminderActivity.java
│   │   ├── TaxDocumentReminderActivity.java
│   │   ├── RefuelReceiptGalleryActivity.java
│   │   ├── VehicleProfileExportActivity.java
│   │   ├── FuelDatabaseHelper.java
│   │   ├── FuelAdapter.java
│   │   └── FuelLog.java
│   └── res/
│       ├── drawable/
│       └── layout/
└── build.gradle.kts