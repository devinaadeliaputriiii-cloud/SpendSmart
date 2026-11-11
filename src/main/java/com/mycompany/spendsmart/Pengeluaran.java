/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

import java.time.LocalDateTime;

public class Pengeluaran extends Transaksi {

    private String kategori;

    public Pengeluaran(String deskripsi, double nominal, String kategori) {
        super(deskripsi, nominal);
        this.kategori = kategori;
    }

    public Pengeluaran(String deskripsi, double nominal, String kategori, LocalDateTime waktu) {
        super(deskripsi, nominal, waktu);
        this.kategori = kategori;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    @Override
    public String getJenis() {
        return "PENGELUARAN";
    }

    @Override
    public String tampilkan() {
        return super.tampilkan() + " | Kategori: " + kategori;
    }
}
