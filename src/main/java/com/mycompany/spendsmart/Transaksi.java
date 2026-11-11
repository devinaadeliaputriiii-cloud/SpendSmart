/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Transaksi {

    private static final DateTimeFormatter FORMAT_FILE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FORMAT_TAMPIL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private String deskripsi;
    private double nominal;
    private LocalDateTime waktu;

    public Transaksi(String deskripsi, double nominal) {
        this.deskripsi = deskripsi;
        this.nominal = nominal;
        this.waktu = LocalDateTime.now();
    }

    public Transaksi(String deskripsi, double nominal, LocalDateTime waktu) {
        this.deskripsi = deskripsi;
        this.nominal = nominal;
        this.waktu = waktu;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public double getNominal() {
        return nominal;
    }

    public String getWaktuTeks() {
        return waktu.format(FORMAT_TAMPIL);
    }

    public String getWaktuFile() {
        return waktu.format(FORMAT_FILE);
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public void setNominal(double nominal) {
        if (nominal > 0) {
            this.nominal = nominal;
        }
    }

    public String getJenis() {
        return "TRANSAKSI";
    }

    public String tampilkan() {
        return "[" + getWaktuTeks() + "] " + getJenis() + " | " + deskripsi + " | " + rupiah(nominal);
    }

    public static String rupiah(double angka) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp%,.0f", angka);
    }

    public static String waktuSekarangFile() {
        return LocalDateTime.now().format(FORMAT_FILE);
    }

    public static LocalDateTime bacaWaktu(String teks) {
        return LocalDateTime.parse(teks, FORMAT_FILE);
    }
}
