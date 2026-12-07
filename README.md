# SpendSmart — Smart Saving & Expense Tracker

SpendSmart adalah aplikasi desktop pencatat keuangan pribadi berbasis Java 17 dan JavaFX. Aplikasi membantu pengguna mencatat pemasukan, pengeluaran per kategori, membuat target tabungan (goals), memantau batas pengeluaran harian, melihat riwayat transaksi, dan membaca ringkasan pengeluaran.

## Fitur

- **Beranda:** saldo bebas, total dana di seluruh goals, pengeluaran hari ini, dan aktivitas terakhir.
- **Pemasukan:** mencatat pemasukan ke saldo utama.
- **Pengeluaran:** mencatat pengeluaran berdasarkan kategori. Pengeluaran ditolak jika saldo tidak mencukupi.
- **Goals:** membuat/mengubah target, menyetor dana, melihat progres dan pesan motivasi. Dana goal terpisah dari saldo utama.
- **Riwayat:** menampilkan transaksi terbaru, pencarian, filter jenis/kategori, dan ekspor CSV.
- **Batas Harian:** menetapkan batas anggaran per kategori dan memantau peringatan pada ambang 80% atau saat terlampaui.
- **Ringkasan:** total pengeluaran setiap kategori, total keseluruhan, pengeluaran hari ini, dan kategori terbesar.
- Data disimpan otomatis pada `riwayat.csv` di direktori kerja aplikasi.

## Arsitektur MVC

```text
src/main/java/com/mycompany/spendsmart/
├── App.java                         # entry point biasa yang memanggil JavaFX
├── SpendSmartApplication.java       # lifecycle JavaFX dan dependency assembly
├── Launcher.java                    # launcher alternatif
├── model/
│   ├── Dompet.java                   # logika bisnis saldo, transaksi, goals, dan batas
│   ├── Goals.java                    # model target tabungan
│   ├── Kategori.java                 # enum kategori pengeluaran
│   ├── Transaksi.java                # superclass transaksi
│   ├── Pemasukan.java                # subclass pemasukan
│   ├── Pengeluaran.java              # subclass pengeluaran
│   └── RiwayatFile.java              # persistensi CSV
├── view/
│   ├── HalamanAwalView.java          # formulir inisialisasi pertama
│   ├── HalamanUtamaView.java         # GUI JavaFX, sidebar, dan halaman fitur
│   └── Gaya.java                     # gaya komponen halaman awal
└── controller/
    ├── MainController.java           # event GUI, navigasi, dialog, refresh View
    ├── DompetController.java         # validasi input dan koordinasi Model
    └── HasilAksi.java                # hasil aksi sukses/peringatan

src/test/java/com/mycompany/spendsmart/
├── model/                            # unit test Model
└── controller/                       # unit test validasi dan alur Controller
```

**Alur MVC:** pengguna berinteraksi dengan View → `MainController` menangani event → `DompetController` memvalidasi input → `Dompet` menjalankan logika bisnis dan `RiwayatFile` menyimpan data → Controller memperbarui View. Model tidak bergantung pada JavaFX.

## Prasyarat

- JDK 17 atau lebih baru
- Apache Maven 3.8 atau lebih baru
- Koneksi internet saat pertama kali Maven mengunduh dependensi (JavaFX dan JUnit)

## Menjalankan aplikasi

Dari direktori root proyek:

```bash
mvn clean javafx:run
```

Di NetBeans, buka folder proyek sebagai Maven Project lalu pilih **Run Project**. Entry point `App` bukan turunan `Application`; pola ini menghindari pesan `JavaFX runtime components are missing` yang dapat muncul jika IDE menjalankan kelas turunan `Application` secara langsung.

## Menjalankan unit test

```bash
mvn clean test
```

Test menggunakan JUnit 5 dan mencakup validasi input normal/tidak valid, nominal nol/negatif, saldo tidak cukup, transaksi, filter riwayat, batas harian, goals, progres setoran, dan exception. Hasil test ditampilkan Maven pada terminal dan laporan rinci tersedia di `target/surefire-reports/`.

## Catatan data

- File `riwayat.csv` dibuat otomatis ketika transaksi, goal, setoran goal, atau batas harian disimpan.
- Jangan menghapus file tersebut jika ingin mempertahankan data aplikasi.
- Fitur ekspor membuat salinan bernama `riwayat-export.csv` pada direktori kerja aplikasi.
