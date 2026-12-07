package com.mycompany.spendsmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Superclass untuk semua catatan uang (pemasukan dan pengeluaran).
 * Menyimpan deskripsi, nominal, dan waktu transaksi.
 */
public class Transaksi {

    public static final String JENIS_TRANSAKSI = "TRANSAKSI";
    public static final String JENIS_PEMASUKAN = "PEMASUKAN";
    public static final String JENIS_PENGELUARAN = "PENGELUARAN";

    private static final DateTimeFormatter FORMAT_FILE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FORMAT_TAMPIL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final Locale LOKAL_INDONESIA = Locale.forLanguageTag("id-ID");
    private static final String FORMAT_RUPIAH = "Rp%,.0f";

    private final String deskripsi;
    private double nominal;
    private final LocalDateTime waktu;

    /**
     * Membuat transaksi baru dengan waktu saat ini.
     *
     * @param deskripsi keterangan transaksi
     * @param nominal jumlah uang
     */
    public Transaksi(String deskripsi, double nominal) {
        this(deskripsi, nominal, LocalDateTime.now());
    }

    /**
     * Membuat transaksi dengan waktu tertentu, misalnya saat dibaca dari file.
     *
     * @param deskripsi keterangan transaksi
     * @param nominal jumlah uang
     * @param waktu waktu terjadinya transaksi
     */
    public Transaksi(String deskripsi, double nominal, LocalDateTime waktu) {
        this.deskripsi = deskripsi;
        this.nominal = nominal;
        this.waktu = waktu;
    }

    /**
     * @return keterangan transaksi
     */
    public String getDeskripsi() {
        return deskripsi;
    }

    /**
     * @return jumlah uang transaksi
     */
    public double getNominal() {
        return nominal;
    }

    /**
     * @return waktu transaksi dalam format tampilan dd-MM-yyyy HH:mm
     */
    public String getWaktuTeks() {
        return waktu.format(FORMAT_TAMPIL);
    }

    /**
     * @return waktu transaksi dalam format penyimpanan yyyy-MM-dd HH:mm:ss
     */
    public String getWaktuFile() {
        return waktu.format(FORMAT_FILE);
    }

    /**
     * Mengubah nominal. Nilai nol atau negatif diabaikan agar data tetap valid.
     *
     * @param nominal nominal baru, harus lebih dari 0
     */
    public void setNominal(double nominal) {
        if (nominal > 0) {
            this.nominal = nominal;
        }
    }

    /**
     * @return jenis transaksi, di-override oleh subclass
     */
    public String getJenis() {
        return JENIS_TRANSAKSI;
    }

    /**
     * @return satu baris teks ringkasan transaksi
     */
    public String tampilkan() {
        return "[" + getWaktuTeks() + "] " + getJenis() + " | " + deskripsi + " | " + rupiah(nominal);
    }

    /**
     * Memformat angka menjadi mata uang rupiah, contoh Rp25.000.
     *
     * @param angka nilai yang diformat
     * @return teks rupiah
     */
    public static String rupiah(double angka) {
        return String.format(LOKAL_INDONESIA, FORMAT_RUPIAH, angka);
    }

    /**
     * @return waktu saat ini dalam format penyimpanan file
     */
    public static String waktuSekarangFile() {
        return LocalDateTime.now().format(FORMAT_FILE);
    }

    /**
     * Mengubah teks waktu dari file menjadi objek waktu.
     *
     * @param teks waktu berformat yyyy-MM-dd HH:mm:ss
     * @return objek waktu
     * @throws java.time.format.DateTimeParseException jika format teks salah
     */
    public static LocalDateTime bacaWaktu(String teks) {
        return LocalDateTime.parse(teks, FORMAT_FILE);
    }
}
