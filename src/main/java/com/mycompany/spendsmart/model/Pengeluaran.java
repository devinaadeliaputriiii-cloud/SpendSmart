package com.mycompany.spendsmart.model;

import java.time.LocalDateTime;

/**
 * Subclass {@link Transaksi} untuk uang yang keluar, lengkap dengan kategori.
 */
public class Pengeluaran extends Transaksi {

    private final String kategori;

    /**
     * Membuat pengeluaran baru dengan waktu saat ini.
     *
     * @param deskripsi keterangan pengeluaran
     * @param nominal jumlah uang
     * @param kategori nama kategori pengeluaran
     */
    public Pengeluaran(String deskripsi, double nominal, String kategori) {
        super(deskripsi, nominal);
        this.kategori = kategori;
    }

    /**
     * Membuat pengeluaran dengan waktu tertentu.
     *
     * @param deskripsi keterangan pengeluaran
     * @param nominal jumlah uang
     * @param kategori nama kategori pengeluaran
     * @param waktu waktu terjadinya pengeluaran
     */
    public Pengeluaran(String deskripsi, double nominal, String kategori, LocalDateTime waktu) {
        super(deskripsi, nominal, waktu);
        this.kategori = kategori;
    }

    /**
     * @return nama kategori pengeluaran
     */
    public String getKategori() {
        return kategori;
    }

    /**
     * @return jenis transaksi, yaitu PENGELUARAN
     */
    @Override
    public String getJenis() {
        return JENIS_PENGELUARAN;
    }

    /**
     * @return satu baris teks ringkasan beserta kategorinya
     */
    @Override
    public String tampilkan() {
        return super.tampilkan() + " | Kategori: " + kategori;
    }
}
